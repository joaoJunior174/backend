package com.sellerdashboard.service;

import com.sellerdashboard.exception.ApiException;
import com.sellerdashboard.exception.ResourceNotFoundException;
import com.sellerdashboard.mapper.ApiClientMapper;
import com.sellerdashboard.model.ApiClient;
import com.sellerdashboard.model.enums.ApiScope;
import com.sellerdashboard.repository.ApiClientRepository;
import com.sellerdashboard.model.ApiClientCreateRequest;
import com.sellerdashboard.model.ApiClientCreatedResponse;
import com.sellerdashboard.model.ApiClientResponse;
import com.sellerdashboard.util.ApiScopeUtils;
import com.sellerdashboard.util.ClientKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApiClientService {

    private final ApiClientRepository apiClientRepository;
    private final ApiClientMapper apiClientMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<ApiClientResponse> list(Long sellerId) {
        return apiClientRepository.findBySellerIdOrderByCreatedAtDesc(sellerId).stream()
                .map(apiClientMapper::toResponse)
                .toList();
    }

    @Transactional
    public ApiClientCreatedResponse create(Long sellerId, ApiClientCreateRequest request) {
        if (request.getScopes() == null || request.getScopes().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "At least one scope is required");
        }
        String clientKey = ClientKeyGenerator.generateKey();
        String clientSecret = ClientKeyGenerator.generateSecret();
        List<ApiScope> scopes = request.getScopes().stream()
                .map(s -> ApiScope.valueOf(s.getValue()))
                .toList();

        ApiClient client = new ApiClient();
        client.setSellerId(sellerId);
        client.setName(request.getName());
        client.setClientKey(clientKey);
        client.setClientSecretHash(passwordEncoder.encode(clientSecret));
        client.setScopes(ApiScopeUtils.toCsv(scopes));
        client.setActive(true);

        ApiClient saved = apiClientRepository.save(client);
        ApiClientCreatedResponse response = apiClientMapper.toCreatedResponse(saved);
        response.setClientSecret(clientSecret);
        log.info("API client created: id={}, clientKey={}, sellerId={}", saved.getId(), clientKey, sellerId);
        return response;
    }

    @Transactional
    public void delete(Long sellerId, Long clientId) {
        ApiClient client = apiClientRepository.findByIdAndSellerId(clientId, sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("API client not found"));
        apiClientRepository.delete(client);
        log.info("API client deleted: id={}, clientKey={}, sellerId={}", clientId, client.getClientKey(), sellerId);
    }
}
