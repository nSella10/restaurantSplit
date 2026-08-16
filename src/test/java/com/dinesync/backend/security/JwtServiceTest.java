package com.dinesync.backend.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService("test-secret-key-must-be-long-enough-for-hmac-sha256-alg");

    @Test
    void issuedTokenParsesBackToTheSameClaimsAndSubject() {
        String token = jwtService.generateToken("diner-123", Map.of("sessionId", "session-abc", "role", "HOST"), Duration.ofHours(1));

        Optional<Claims> claims = jwtService.parseClaims(token);

        assertThat(claims).isPresent();
        assertThat(claims.get().getSubject()).isEqualTo("diner-123");
        assertThat(claims.get().get("sessionId", String.class)).isEqualTo("session-abc");
        assertThat(claims.get().get("role", String.class)).isEqualTo("HOST");
    }

    @Test
    void expiredTokenFailsToParse() {
        String token = jwtService.generateToken("diner-123", Map.of(), Duration.ofSeconds(-10));

        Optional<Claims> claims = jwtService.parseClaims(token);

        assertThat(claims).isEmpty();
    }

    @Test
    void malformedTokenFailsToParse() {
        Optional<Claims> claims = jwtService.parseClaims("not-a-real-token");

        assertThat(claims).isEmpty();
    }

    @Test
    void tokenSignedWithADifferentSecretIsRejected() {
        JwtService otherService = new JwtService("a-completely-different-secret-key-of-sufficient-length");
        String token = otherService.generateToken("diner-123", Map.of(), Duration.ofHours(1));

        Optional<Claims> claims = jwtService.parseClaims(token);

        assertThat(claims).isEmpty();
    }
}
