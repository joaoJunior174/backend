package com.hackerrank.challenge.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class BulkImportIntegrationTest {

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
    void importCatalogsCsv() throws Exception {
        String csv = """
                name,status
                Catálogo CSV Novo,ENABLED
                Eletrônicos,DISABLED
                """;
        MockMultipartFile file = new MockMultipartFile(
                "file", "catalogs.csv", "text/csv", csv.getBytes());
        mockMvc.perform(multipart("/api/v1/catalogs/import")
                        .file(file)
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").isNumber())
                .andExpect(jsonPath("$.updated").isNumber());
    }

    @Test
    void importProductsCsvWithCatalogLink() throws Exception {
        String csv = """
                sku,name,price,status,description,catalog_ids
                CSV-SKU-001,Produto CSV,25.90,ENABLED,Descrição,1
                """;
        MockMultipartFile file = new MockMultipartFile(
                "file", "products.csv", "text/csv", csv.getBytes());
        mockMvc.perform(multipart("/api/v1/products/import")
                        .file(file)
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(1))
                .andExpect(jsonPath("$.errors").isEmpty());
    }
}
