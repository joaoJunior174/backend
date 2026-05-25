package com.hackerrank.challenge.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class ApiClientTokenAuthorizationIntegrationTest {

    private static final String SELLER_LOGIN = """
            {"username":"seller1","password":"changeme"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String sellerToken;
    private String clientKey;
    private String clientSecret;
    private String clientToken;

    @BeforeEach
    void setUp() throws Exception {
        sellerToken = loginSeller();
        JsonNode created = createApiClient();
        clientKey = created.get("clientKey").asText();
        clientSecret = created.get("clientSecret").asText();
        clientToken = exchangeClientToken(clientKey, clientSecret);
    }

    @Test
    void exchangeClientTokenWithValidCredentials() throws Exception {
        mockMvc.perform(post("/api/v1/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tokenRequestBody(clientKey, clientSecret)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.sellerId").value(1001))
                .andExpect(jsonPath("$.scopes[0]").value("BUYER_MESSAGING"));
    }

    @Test
    void exchangeClientTokenWithInvalidSecretReturns401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tokenRequestBody(clientKey, "wrong-secret")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("AUTHENTICATION_ERROR"));
    }

    @Test
    void clientTokenCanAccessAllowedBuyerMessagingEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/orders/1/questions")
                        .header("Authorization", bearer(clientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        mockMvc.perform(post("/api/v1/questions/1/buyer-messages")
                        .header("Authorization", bearer(clientToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Mensagem via token de cliente\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.text").value("Mensagem via token de cliente"));
    }

    @Test
    void clientTokenIsDeniedOnNonAllowedEndpoints() throws Exception {
        expectAccessDenied(get("/api/v1/orders").header("Authorization", bearer(clientToken)));
        expectAccessDenied(get("/api/v1/catalogs").header("Authorization", bearer(clientToken)));
        expectAccessDenied(get("/api/v1/products").header("Authorization", bearer(clientToken)));
        expectAccessDenied(get("/api/v1/questions/open").header("Authorization", bearer(clientToken)));
        expectAccessDenied(post("/api/v1/questions/1/answers")
                .header("Authorization", bearer(clientToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"text\":\"Resposta bloqueada\"}"));
        expectAccessDenied(get("/api/v1/security/clients").header("Authorization", bearer(clientToken)));
        expectAccessDenied(post("/api/v1/orders/1/questions/resolve")
                .header("Authorization", bearer(clientToken)));
    }

    @Test
    void clientTokenCannotManageSecurityClients() throws Exception {
        mockMvc.perform(post("/api/v1/security/clients")
                        .header("Authorization", bearer(clientToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Hack\",\"scopes\":[\"BUYER_MESSAGING\"]}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("ACCESS_DENIED"));
    }

    private void expectAccessDenied(MockHttpServletRequestBuilder request) throws Exception {
        mockMvc.perform(request)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("ACCESS_DENIED"));
    }

    private String loginSeller() throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SELLER_LOGIN))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).get("accessToken").asText();
    }

    private JsonNode createApiClient() throws Exception {
        String body = """
                {"name":"Test API Client Auth","scopes":["BUYER_MESSAGING"]}
                """;
        String response = mockMvc.perform(post("/api/v1/security/clients")
                        .header("Authorization", bearer(sellerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response);
    }

    private String exchangeClientToken(String key, String secret) throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tokenRequestBody(key, secret)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).get("accessToken").asText();
    }

    private static String tokenRequestBody(String clientKey, String clientSecret) {
        return """
                {"clientKey":"%s","clientSecret":"%s"}
                """.formatted(clientKey, clientSecret);
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}
