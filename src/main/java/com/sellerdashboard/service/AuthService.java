package com.sellerdashboard.service;

import com.sellerdashboard.exception.ApiException;
import com.sellerdashboard.model.SellerAccount;
import com.sellerdashboard.model.LoginRequest;
import com.sellerdashboard.model.LoginResponse;
import com.sellerdashboard.security.JwtService;
import com.sellerdashboard.security.SellerUserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SellerUserDetailsService sellerUserDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        SellerAccount account = sellerUserDetailsService.loadAccount(request.getUsername());
        if (!passwordEncoder.matches(request.getPassword(), account.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "AUTHENTICATION_ERROR", "Invalid credentials");
        }
        String token = jwtService.generateSellerToken(account.getSellerId(), account.getUsername());
        LoginResponse response = new LoginResponse();
        response.setAccessToken(token);
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtService.getExpirationMs());
        response.setSellerId(account.getSellerId());
        log.info("Seller login successful: sellerId={}, username={}", account.getSellerId(), account.getUsername());
        return response;
    }
}
