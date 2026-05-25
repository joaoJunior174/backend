package com.hackerrank.challenge.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("test-secret-key-with-at-least-32-chars");
        properties.setExpirationMs(3600000L);
        jwtService = new JwtService(properties);
    }

    @Test
    void generatesAndParsesToken() {
        String token = jwtService.generateSellerToken(1001L, "seller1");
        SellerPrincipal principal = jwtService.parseSellerPrincipal(token);
        assertThat(principal.getSellerId()).isEqualTo(1001L);
        assertThat(principal.getUsername()).isEqualTo("seller1");
    }
}
