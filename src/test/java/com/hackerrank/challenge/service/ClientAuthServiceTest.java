package com.hackerrank.challenge.service;

import com.hackerrank.challenge.exception.ApiException;
import com.hackerrank.challenge.model.ApiClient;
import com.hackerrank.challenge.repository.ApiClientRepository;
import com.hackerrank.challenge.model.ClientTokenRequest;
import com.hackerrank.challenge.model.ClientTokenResponse;
import com.hackerrank.challenge.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientAuthServiceTest {

    @Mock
    private ApiClientRepository apiClientRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @InjectMocks
    private ClientAuthService clientAuthService;

    @Test
    void exchangeTokenWithValidCredentials() {
        ApiClient client = new ApiClient();
        client.setSellerId(1001L);
        client.setClientKey("sk_demo");
        client.setClientSecretHash("hash");
        client.setScopes("BUYER_MESSAGING");
        client.setActive(true);

        ClientTokenRequest request = new ClientTokenRequest();
        request.setClientKey("sk_demo");
        request.setClientSecret("secret");

        when(apiClientRepository.findByClientKey("sk_demo")).thenReturn(Optional.of(client));
        when(passwordEncoder.matches("secret", "hash")).thenReturn(true);
        when(jwtService.generateApiClientToken(eq(1001L), eq("sk_demo"), any())).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        ClientTokenResponse response = clientAuthService.exchangeToken(request);

        assertThat(response.getAccessToken()).isEqualTo("jwt-token");
        assertThat(response.getSellerId()).isEqualTo(1001L);
        assertThat(response.getScopes()).hasSize(1);
    }

    @Test
    void exchangeTokenWithWrongSecretThrows() {
        ApiClient client = new ApiClient();
        client.setActive(true);
        client.setClientSecretHash("hash");
        client.setScopes("BUYER_MESSAGING");

        ClientTokenRequest request = new ClientTokenRequest();
        request.setClientKey("sk_demo");
        request.setClientSecret("wrong");

        when(apiClientRepository.findByClientKey("sk_demo")).thenReturn(Optional.of(client));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        assertThatThrownBy(() -> clientAuthService.exchangeToken(request))
                .isInstanceOf(ApiException.class);
    }
}
