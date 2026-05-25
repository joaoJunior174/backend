package com.hackerrank.challenge.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackerrank.challenge.model.SellerAccount;
import com.hackerrank.challenge.repository.SellerAccountRepository;
import com.hackerrank.challenge.model.LoginRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private SellerAccountRepository sellerAccountRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void seedSeller() {
        sellerAccountRepository.deleteAll();
        SellerAccount account = new SellerAccount();
        account.setSellerId(1001L);
        account.setUsername("seller1");
        account.setPasswordHash(passwordEncoder.encode("changeme"));
        account.setActive(true);
        sellerAccountRepository.save(account);
    }

    @Test
    void loginReturnsToken() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("seller1");
        request.setPassword("changeme");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.sellerId").value(1001));
    }

    @Test
    void protectedEndpointWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("AUTHENTICATION_ERROR"));
    }
}
