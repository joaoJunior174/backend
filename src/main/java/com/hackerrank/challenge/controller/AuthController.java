package com.hackerrank.challenge.controller;

import com.hackerrank.challenge.rest.api.AuthApi;
import com.hackerrank.challenge.model.ClientTokenRequest;
import com.hackerrank.challenge.model.ClientTokenResponse;
import com.hackerrank.challenge.model.LoginRequest;
import com.hackerrank.challenge.model.LoginResponse;
import com.hackerrank.challenge.service.AuthService;
import com.hackerrank.challenge.service.ClientAuthService;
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
