package com.sellerdashboard.controller;

import com.sellerdashboard.rest.api.SecurityApi;
import com.sellerdashboard.model.ApiClientCreateRequest;
import com.sellerdashboard.model.ApiClientCreatedResponse;
import com.sellerdashboard.model.ApiClientResponse;
import com.sellerdashboard.security.SecurityUtils;
import com.sellerdashboard.service.ApiClientService;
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
