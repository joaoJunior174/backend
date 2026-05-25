package com.hackerrank.challenge.security;

import com.hackerrank.challenge.model.enums.ApiScope;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceApiClientTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("test-secret-key-with-at-least-32-chars");
        properties.setExpirationMs(3600000L);
        jwtService = new JwtService(properties);
    }

    @Test
    void generatesAndParsesApiClientToken() {
        String token = jwtService.generateApiClientToken(1001L, "sk_test", List.of(ApiScope.BUYER_MESSAGING));
        Object principal = jwtService.parsePrincipal(token);
        assertThat(principal).isInstanceOf(ApiClientPrincipal.class);
        ApiClientPrincipal client = (ApiClientPrincipal) principal;
        assertThat(client.getSellerId()).isEqualTo(1001L);
        assertThat(client.getClientKey()).isEqualTo("sk_test");
        assertThat(client.getScopes()).containsExactly(ApiScope.BUYER_MESSAGING);
    }
}
