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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class ProductCatalogIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String sellerToken;

    @BeforeEach
    void login() throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"seller1\",\"password\":\"changeme\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        sellerToken = objectMapper.readTree(response).get("accessToken").asText();
    }

    @Test
    void productWithoutCatalogThenAssign() throws Exception {
        String productBody = """
                {"sku":"INT-SKU-001","name":"Produto Integração","price":10.5,"status":"ENABLED"}
                """;
        String created = mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.catalogIds").isEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long productId = objectMapper.readTree(created).get("id").asLong();

        String catalogBody = """
                {"name":"Catálogo Integração","status":"ENABLED"}
                """;
        String catalogCreated = mockMvc.perform(post("/api/v1/catalogs")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(catalogBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long catalogId = objectMapper.readTree(catalogCreated).get("id").asLong();

        mockMvc.perform(post("/api/v1/catalogs/" + catalogId + "/products")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productIds\":[" + productId + "]}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/products/" + productId)
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.catalogIds[0]").value(catalogId));

        mockMvc.perform(delete("/api/v1/catalogs/" + catalogId + "/products/" + productId)
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/catalogs/" + catalogId + "/products")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));

        mockMvc.perform(get("/api/v1/products/" + productId)
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.catalogIds").isEmpty());

        mockMvc.perform(delete("/api/v1/products/" + productId)
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/v1/catalogs/" + catalogId)
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void assignStandaloneProductToCatalog() throws Exception {
        mockMvc.perform(post("/api/v1/catalogs/1/products")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productIds\":[5]}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/products/5")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.catalogIds[0]").value(1));
    }

    @Test
    void assignProductsTwiceIsIdempotent() throws Exception {
        String productBody = """
                {"sku":"INT-SKU-DUP","name":"Dup Assign","price":5,"status":"ENABLED"}
                """;
        String created = mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long productId = objectMapper.readTree(created).get("id").asLong();

        String catalogBody = """
                {"name":"Cat Dup","status":"ENABLED"}
                """;
        String catalogCreated = mockMvc.perform(post("/api/v1/catalogs")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(catalogBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long catalogId = objectMapper.readTree(catalogCreated).get("id").asLong();

        String assignBody = "{\"productIds\":[" + productId + "]}";
        mockMvc.perform(post("/api/v1/catalogs/" + catalogId + "/products")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(assignBody))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/v1/catalogs/" + catalogId + "/products")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(assignBody))
                .andExpect(status().isNoContent());
    }

    @Test
    void listProductsWithStatusFilter() throws Exception {
        mockMvc.perform(get("/api/v1/products?status=ENABLED&name=Smartphone")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void updateCatalogStatus() throws Exception {
        mockMvc.perform(put("/api/v1/catalogs/1")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Eletrônicos\",\"status\":\"DISABLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISABLED"));
    }
}
