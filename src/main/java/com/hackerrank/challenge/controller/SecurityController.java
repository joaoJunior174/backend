package com.hackerrank.challenge.controller;

import com.hackerrank.challenge.rest.api.SecurityApi;
import com.hackerrank.challenge.model.ApiClientCreateRequest;
import com.hackerrank.challenge.model.ApiClientCreatedResponse;
import com.hackerrank.challenge.model.ApiClientResponse;
import com.hackerrank.challenge.security.SecurityUtils;
import com.hackerrank.challenge.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("${base.path}")
public class SecurityController implements SecurityApi {

    private final ApiClientService apiClientService;

    @Override
    public ResponseEntity<List<ApiClientResponse>> listApiClients() {
        return ResponseEntity.ok(apiClientService.list(SecurityUtils.currentSellerId()));
    }

    @Override
    public ResponseEntity<ApiClientCreatedResponse> createApiClient(ApiClientCreateRequest apiClientCreateRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(apiClientService.create(SecurityUtils.currentSellerId(), apiClientCreateRequest));
    }

    @Override
    public ResponseEntity<Void> deleteApiClient(Long clientId) {
        apiClientService.delete(SecurityUtils.currentSellerId(), clientId);
        return ResponseEntity.noContent().build();
    }
}
