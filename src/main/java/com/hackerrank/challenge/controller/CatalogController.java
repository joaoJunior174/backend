package com.hackerrank.challenge.controller;

import com.hackerrank.challenge.rest.api.CatalogsApi;
import com.hackerrank.challenge.model.CatalogCreateRequest;
import com.hackerrank.challenge.model.CatalogPageResponse;
import com.hackerrank.challenge.model.CatalogProductAssignRequest;
import com.hackerrank.challenge.model.CatalogResponse;
import com.hackerrank.challenge.model.CatalogStatus;
import com.hackerrank.challenge.model.CatalogUpdateRequest;
import com.hackerrank.challenge.security.SecurityUtils;
import com.hackerrank.challenge.service.CatalogService;
import com.hackerrank.challenge.service.ProductService;
import com.hackerrank.challenge.util.PageableUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("${base.path}")
public class CatalogController implements CatalogsApi {

    private final CatalogService catalogService;
    private final ProductService productService;

    @Override
    public ResponseEntity<CatalogPageResponse> listCatalogs(
            Integer page, Integer size, List<String> sort, String name, CatalogStatus status) {
        return ResponseEntity.ok(catalogService.list(
                SecurityUtils.currentSellerId(),
                name,
                status,
                PageableUtils.of(page, size, sort)));
    }

    @Override
    public ResponseEntity<CatalogResponse> createCatalog(CatalogCreateRequest catalogCreateRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(catalogService.create(SecurityUtils.currentSellerId(), catalogCreateRequest));
    }

    @Override
    public ResponseEntity<CatalogResponse> getCatalog(Long catalogId) {
        return ResponseEntity.ok(catalogService.get(SecurityUtils.currentSellerId(), catalogId));
    }

    @Override
    public ResponseEntity<CatalogResponse> updateCatalog(Long catalogId, CatalogUpdateRequest catalogUpdateRequest) {
        return ResponseEntity.ok(catalogService.update(SecurityUtils.currentSellerId(), catalogId, catalogUpdateRequest));
    }

    @Override
    public ResponseEntity<Void> deleteCatalog(Long catalogId) {
        catalogService.delete(SecurityUtils.currentSellerId(), catalogId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> assignProductsToCatalog(Long catalogId, CatalogProductAssignRequest request) {
        productService.assignToCatalog(SecurityUtils.currentSellerId(), catalogId, request);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> unassignProductFromCatalog(Long catalogId, Long productId) {
        productService.unassignFromCatalog(SecurityUtils.currentSellerId(), catalogId, productId);
        return ResponseEntity.noContent().build();
    }
}
