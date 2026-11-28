package com.resolvenow.gateway.filter;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.security.Key;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class AuthenticationFilterTest {

    private static final String SECRET = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";

    private AuthenticationFilter filter;
    private GatewayFilter gatewayFilter;

    @BeforeEach
    void setUp() {
        filter = new AuthenticationFilter();
        ReflectionTestUtils.setField(filter, "secretKey", SECRET);
        gatewayFilter = filter.apply(new AuthenticationFilter.Config());
    }

    @Test
    void openEndpoint_allowsThroughWithoutAuthHeader() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/auth/login").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        AtomicReference<ServerWebExchange> passed = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            passed.set(ex);
            return Mono.empty();
        };

        gatewayFilter.filter(exchange, chain).block();

        assertThat(passed.get()).isNotNull();
        assertThat(exchange.getResponse().getStatusCode()).isNull();
    }

    @Test
    void securedEndpoint_missingAuthHeader_returns401() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/complaints").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        GatewayFilterChain chain = ex -> Mono.error(new AssertionError("Should not reach chain"));

        gatewayFilter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void securedEndpoint_invalidToken_returns401() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/complaints")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        GatewayFilterChain chain = ex -> Mono.error(new AssertionError("Should not reach chain"));

        gatewayFilter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void securedEndpoint_validToken_injectsUserHeaders() {
        Key key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET));
        String jwt = Jwts.builder()
                .setSubject("alice@example.com")
                .claim("userId", 42)
                .claim("role", "CUSTOMER")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/complaints")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        AtomicReference<ServerWebExchange> passed = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            passed.set(ex);
            return Mono.empty();
        };

        gatewayFilter.filter(exchange, chain).block();

        assertThat(passed.get()).isNotNull();
        HttpHeaders mutatedHeaders = passed.get().getRequest().getHeaders();
        assertThat(mutatedHeaders.getFirst("loggedInUser")).isEqualTo("alice@example.com");
        assertThat(mutatedHeaders.getFirst("userId")).isEqualTo("42");
        assertThat(mutatedHeaders.getFirst("userRole")).isEqualTo("CUSTOMER");
    }
}
