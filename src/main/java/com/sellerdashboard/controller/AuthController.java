package com.sellerdashboard.controller;

import com.sellerdashboard.rest.api.AuthApi;
import com.sellerdashboard.model.ClientTokenRequest;
import com.sellerdashboard.model.ClientTokenResponse;
import com.sellerdashboard.model.LoginRequest;
import com.sellerdashboard.model.LoginResponse;
import com.sellerdashboard.service.AuthService;
import com.sellerdashboard.service.ClientAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("${base.path}")
public class AuthController implements AuthApi {

    private final AuthService authService;
    private final ClientAuthService clientAuthService;

    @Override
    public ResponseEntity<LoginResponse> login(LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest));
    }

    @Override
    public ResponseEntity<ClientTokenResponse> exchangeClientToken(ClientTokenRequest clientTokenRequest) {
        return ResponseEntity.ok(clientAuthService.exchangeToken(clientTokenRequest));
    }
}
