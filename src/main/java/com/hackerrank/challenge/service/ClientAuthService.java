package com.hackerrank.challenge.service;

import com.hackerrank.challenge.exception.ApiException;
import com.hackerrank.challenge.model.ApiClient;
import com.hackerrank.challenge.repository.ApiClientRepository;
import com.hackerrank.challenge.model.ClientTokenRequest;
import com.hackerrank.challenge.model.ClientTokenResponse;
import com.hackerrank.challenge.security.JwtService;
import com.hackerrank.challenge.util.ApiScopeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientAuthService {

    private final ApiClientRepository apiClientRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public ClientTokenResponse exchangeToken(ClientTokenRequest request) {
        ApiClient client = apiClientRepository.findByClientKey(request.getClientKey())
                .orElseThrow(() -> invalidCredentials());
        if (!client.isActive()) {
            throw invalidCredentials();
        }
        if (!passwordEncoder.matches(request.getClientSecret(), client.getClientSecretHash())) {
            throw invalidCredentials();
        }
        var scopes = ApiScopeUtils.fromCsv(client.getScopes());
        String token = jwtService.generateApiClientToken(client.getSellerId(), client.getClientKey(), scopes);
        ClientTokenResponse response = new ClientTokenResponse();
        response.setAccessToken(token);
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtService.getExpirationMs());
        response.setSellerId(client.getSellerId());
        response.setScopes(scopes.stream()
                .map(s -> com.hackerrank.challenge.model.ApiScope.fromValue(s.name()))
                .toList());
        log.info("API client token issued: clientKey={}, sellerId={}", client.getClientKey(), client.getSellerId());
        return response;
    }

    private ApiException invalidCredentials() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "AUTHENTICATION_ERROR", "Invalid client credentials");
    }
}
