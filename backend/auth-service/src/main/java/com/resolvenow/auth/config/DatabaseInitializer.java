package com.resolvenow.auth.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import java.sql.*;

/**
 * Automatically creates the target PostgreSQL database if it does not exist.
 * Runs before Spring JPA initialises, so services never fail with "database does not exist".
 *
 * Strategy:
 *   1. Parse the target DB name from the configured datasource URL.
 *   2. Open a temporary connection to the always-present 'postgres' system database.
 *   3. Create the target DB only when it is absent.
 *   4. Return a properly configured HikariCP DataSource pointing at the target DB.
 */
@Configuration
@Profile("!test")
public class DatabaseInitializer {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);
    private static final String DRIVER   = "org.postgresql.Driver";
    private static final String ADMIN_DB = "postgres";  // system DB, always present

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    /** Primary DataSource — Spring Boot auto-config backs off when this bean is present. */
    @Primary
    @Bean
    public DataSource dataSource() {
        ensureDatabaseExists(url, username, password);
        return buildHikari(url, username, password);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private static void ensureDatabaseExists(String targetUrl, String user, String pass) {
        String dbName   = parseDbName(targetUrl);
        String adminUrl = replaceDbName(targetUrl, ADMIN_DB);

        try (Connection conn = DriverManager.getConnection(adminUrl, user, pass)) {

            if (dbExists(conn, dbName)) {
                log.info("[DB-Init] '{}' already exists — skipping creation.", dbName);
                return;
            }

            log.info("[DB-Init] '{}' not found — creating ...", dbName);
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("CREATE DATABASE \"" + dbName + "\"");
            }
            log.info("[DB-Init] '{}' created successfully.", dbName);

        } catch (SQLException e) {
            log.error("[DB-Init] Could not auto-create '{}': {}", dbName, e.getMessage());
        }
    }

    private static boolean dbExists(Connection conn, String dbName) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM pg_database WHERE datname = ?")) {
            ps.setString(1, dbName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Extracts 'soa_project' from 'jdbc:postgresql://localhost:5432/soa_project' */
    private static String parseDbName(String url) {
        return url.substring(url.lastIndexOf('/') + 1).split("\\?")[0];
    }

    /** Replaces the DB segment: '…/soa_project' → '…/postgres' */
    private static String replaceDbName(String url, String newDb) {
        return url.substring(0, url.lastIndexOf('/') + 1) + newDb;
    }

    private static DataSource buildHikari(String url, String user, String pass) {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(url);
        cfg.setUsername(user);
        cfg.setPassword(pass);
        cfg.setDriverClassName(DRIVER);
        cfg.setMaximumPoolSize(10);
        cfg.setConnectionTimeout(30_000);
        return new HikariDataSource(cfg);
    }
}
