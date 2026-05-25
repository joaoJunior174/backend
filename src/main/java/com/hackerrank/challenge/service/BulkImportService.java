package com.hackerrank.challenge.service;

import com.hackerrank.challenge.exception.ApiException;
import com.hackerrank.challenge.model.Catalog;
import com.hackerrank.challenge.model.CatalogProduct;
import com.hackerrank.challenge.model.Product;
import com.hackerrank.challenge.model.enums.CatalogStatus;
import com.hackerrank.challenge.model.enums.ProductStatus;
import com.hackerrank.challenge.repository.CatalogProductRepository;
import com.hackerrank.challenge.repository.CatalogRepository;
import com.hackerrank.challenge.repository.ProductRepository;
import com.hackerrank.challenge.model.BulkImportResponse;
import com.hackerrank.challenge.util.CsvParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BulkImportService {

    private final CatalogRepository catalogRepository;
    private final ProductRepository productRepository;
    private final CatalogProductRepository catalogProductRepository;

    @Transactional
    public BulkImportResponse importCatalogs(Long sellerId, MultipartFile file) {
        validateFile(file);
        BulkImportResponse result = new BulkImportResponse();
        try {
            List<Map<String, String>> rows = CsvParser.parse(file.getInputStream());
            int line = 2;
            for (Map<String, String> row : rows) {
                try {
                    String name = required(row, "name", line);
                    CatalogStatus status = parseCatalogStatus(row.getOrDefault("status", "ENABLED"), line);
                    Optional<Catalog> existing = catalogRepository.findBySellerIdAndNameIgnoreCase(sellerId, name);
                    if (existing.isPresent()) {
                        Catalog catalog = existing.get();
                        catalog.setStatus(status);
                        catalogRepository.save(catalog);
                        result.setUpdated(result.getUpdated() + 1);
                    } else {
                        Catalog catalog = new Catalog();
                        catalog.setSellerId(sellerId);
                        catalog.setName(name);
                        catalog.setStatus(status);
                        catalogRepository.save(catalog);
                        result.setCreated(result.getCreated() + 1);
                    }
                } catch (ApiException ex) {
                    result.getErrors().add(new BulkImportResponse.ImportLineError(line, ex.getMessage()));
                    result.setSkipped(result.getSkipped() + 1);
                }
                line++;
            }
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Invalid CSV file");
        }
        log.info("Catalog CSV import: sellerId={}, created={}, updated={}, skipped={}",
                sellerId, result.getCreated(), result.getUpdated(), result.getSkipped());
        return result;
    }

    @Transactional
    public BulkImportResponse importProducts(Long sellerId, MultipartFile file) {
        validateFile(file);
        BulkImportResponse result = new BulkImportResponse();
        try {
            List<Map<String, String>> rows = CsvParser.parse(file.getInputStream());
            int line = 2;
            for (Map<String, String> row : rows) {
                try {
                    String sku = required(row, "sku", line);
                    String name = required(row, "name", line);
                    BigDecimal price = new BigDecimal(required(row, "price", line).replace(',', '.'));
                    ProductStatus status = parseProductStatus(row.getOrDefault("status", "ENABLED"), line);
                    String description = row.getOrDefault("description", "");

                    Optional<Product> existing = productRepository.findBySellerIdAndSku(sellerId, sku);
                    Product product;
                    if (existing.isPresent()) {
                        product = existing.get();
                        product.setName(name);
                        product.setDescription(description);
                        product.setPrice(price);
                        product.setStatus(status);
                        productRepository.save(product);
                        result.setUpdated(result.getUpdated() + 1);
                    } else {
                        product = new Product();
                        product.setSellerId(sellerId);
                        product.setSku(sku);
                        product.setName(name);
                        product.setDescription(description);
                        product.setPrice(price);
                        product.setStatus(status);
                        product = productRepository.save(product);
                        result.setCreated(result.getCreated() + 1);
                    }
                    assignCatalogsFromRow(sellerId, product.getId(), row.get("catalog_ids"), line);
                } catch (ApiException ex) {
                    result.getErrors().add(new BulkImportResponse.ImportLineError(line, ex.getMessage()));
                    result.setSkipped(result.getSkipped() + 1);
                } catch (NumberFormatException ex) {
                    result.getErrors().add(new BulkImportResponse.ImportLineError(line, "Invalid price format"));
                    result.setSkipped(result.getSkipped() + 1);
                }
                line++;
            }
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Invalid CSV file");
        }
        log.info("Product CSV import: sellerId={}, created={}, updated={}, skipped={}",
                sellerId, result.getCreated(), result.getUpdated(), result.getSkipped());
        return result;
    }

    private void assignCatalogsFromRow(Long sellerId, Long productId, String catalogIdsRaw, int line) {
        if (catalogIdsRaw == null || catalogIdsRaw.isBlank()) {
            return;
        }
        for (String part : catalogIdsRaw.split(";")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            long catalogId;
            try {
                catalogId = Long.parseLong(trimmed);
            } catch (NumberFormatException ex) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                        "Invalid catalog_ids at line " + line);
            }
            Catalog catalog = catalogRepository.findByIdAndSellerId(catalogId, sellerId)
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                            "Catalog " + catalogId + " not found at line " + line));
            if (!catalogProductRepository.existsByCatalogIdAndProductId(catalog.getId(), productId)) {
                catalogProductRepository.save(new CatalogProduct(catalog.getId(), productId));
            }
        }
    }

    private static void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "CSV file is required");
        }
        String name = file.getOriginalFilename();
        if (name != null && !name.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "File must be a .csv");
        }
    }

    private static String required(Map<String, String> row, String key, int line) {
        String value = row.get(key);
        if (value == null || value.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                    "Missing column '" + key + "' at line " + line);
        }
        return value.trim();
    }

    private static CatalogStatus parseCatalogStatus(String raw, int line) {
        try {
            return CatalogStatus.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                    "Invalid catalog status at line " + line + ". Use ENABLED or DISABLED");
        }
    }

    private static ProductStatus parseProductStatus(String raw, int line) {
        try {
            return ProductStatus.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                    "Invalid product status at line " + line + ". Use ENABLED or DISABLED");
        }
    }
}
