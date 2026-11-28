package com.resolvenow.auth.security;

import com.resolvenow.auth.entity.Role;
import com.resolvenow.auth.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;
    private User user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);

        user = User.builder()
                .id(42L)
                .name("Alice")
                .email("alice@example.com")
                .password("encoded")
                .role(Role.ADMIN)
                .build();
    }

    @Test
    void generateAndValidateToken_embedsSubjectRoleAndUserId() {
        String token = jwtService.generateToken(user);

        assertThat(jwtService.extractUsername(token)).isEqualTo("alice@example.com");
        assertThat(jwtService.isTokenValid(token, user)).isTrue();

        String role = jwtService.extractClaim(token, claims -> claims.get("role", String.class));
        Integer userId = jwtService.extractClaim(token, claims -> claims.get("userId", Integer.class));
        assertThat(role).isEqualTo("ADMIN");
        assertThat(userId).isEqualTo(42);
    }
}
