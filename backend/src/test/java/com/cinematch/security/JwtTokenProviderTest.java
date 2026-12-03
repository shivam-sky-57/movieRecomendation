package com.cinematch.security;

import com.cinematch.config.JwtProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    JwtTokenProvider provider;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties();
        props.setSecret("test-secret-that-is-at-least-256-bits-long-for-hs256-algorithm-padding");
        props.setExpiryMs(3_600_000L);
        props.setRefreshExpiryMs(86_400_000L);
        provider = new JwtTokenProvider(props);
    }

    private UserDetails userDetails(String email, String role) {
        return User.builder()
                .username(email)
                .password("n/a")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + role)))
                .build();
    }

    @Test
    void generateAndValidateAccessToken() {
        String token = provider.generateAccessToken(userDetails("test@example.com", "USER"));
        assertThat(token).isNotBlank();
        assertThat(provider.validateToken(token)).isTrue();
    }

    @Test
    void extractEmailFromToken() {
        String token = provider.generateAccessToken(userDetails("user@example.com", "USER"));
        assertThat(provider.extractEmail(token)).isEqualTo("user@example.com");
    }

    @Test
    void extractRoleFromToken() {
        String token = provider.generateAccessToken(userDetails("admin@example.com", "ADMIN"));
        assertThat(provider.extractRole(token)).isEqualTo("ROLE_ADMIN");
    }

    @Test
    void expiredTokenFailsValidation() {
        JwtProperties shortLived = new JwtProperties();
        shortLived.setSecret("test-secret-that-is-at-least-256-bits-long-for-hs256-algorithm-padding");
        shortLived.setExpiryMs(1L); // 1 ms — immediately expired
        shortLived.setRefreshExpiryMs(1L);
        JwtTokenProvider shortProvider = new JwtTokenProvider(shortLived);

        String token = shortProvider.generateAccessToken(userDetails("exp@example.com", "USER"));
        // Sleep to ensure expiry
        try { Thread.sleep(10); } catch (InterruptedException ignored) {}

        assertThat(shortProvider.validateToken(token)).isFalse();
    }

    @Test
    void invalidTokenFailsValidation() {
        assertThat(provider.validateToken("not.a.valid.token")).isFalse();
    }

    @Test
    void generateRefreshToken() {
        String token = provider.generateRefreshToken(userDetails("test@example.com", "USER"));
        assertThat(token).isNotBlank();
        assertThat(provider.validateToken(token)).isTrue();
        assertThat(provider.extractEmail(token)).isEqualTo("test@example.com");
    }
}
