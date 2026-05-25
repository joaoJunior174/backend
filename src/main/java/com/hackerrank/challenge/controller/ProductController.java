package com.hackerrank.challenge.controller;

import com.hackerrank.challenge.rest.api.ProductsApi;
import com.hackerrank.challenge.model.ProductCreateRequest;
import com.hackerrank.challenge.model.ProductPageResponse;
import com.hackerrank.challenge.model.ProductResponse;
import com.hackerrank.challenge.model.ProductStatus;
import com.hackerrank.challenge.model.ProductUpdateRequest;
import com.hackerrank.challenge.security.SecurityUtils;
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
public class ProductController implements ProductsApi {

    private final ProductService productService;

    @Override
    public ResponseEntity<ProductPageResponse> listProducts(
            Integer page, Integer size, List<String> sort, String sku, String name, ProductStatus status) {
        return ResponseEntity.ok(productService.list(
                SecurityUtils.currentSellerId(), sku, name, status, PageableUtils.of(page, size, sort)));
    }

    @Override
    public ResponseEntity<ProductResponse> createProductStandalone(ProductCreateRequest productCreateRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.create(SecurityUtils.currentSellerId(), productCreateRequest));
    }

    @Override
    public ResponseEntity<ProductPageResponse> listProductsByCatalog(
            Long catalogId, Integer page, Integer size, List<String> sort, String sku, String name, ProductStatus status) {
        return ResponseEntity.ok(productService.listByCatalog(
                SecurityUtils.currentSellerId(), catalogId, sku, name, status, PageableUtils.of(page, size, sort)));
    }

    @Override
    public ResponseEntity<ProductResponse> getProduct(Long productId) {
        return ResponseEntity.ok(productService.get(SecurityUtils.currentSellerId(), productId));
    }

    @Override
    public ResponseEntity<ProductResponse> updateProduct(Long productId, ProductUpdateRequest productUpdateRequest) {
        return ResponseEntity.ok(productService.update(SecurityUtils.currentSellerId(), productId, productUpdateRequest));
    }

    @Override
    public ResponseEntity<Void> deleteProduct(Long productId) {
        productService.delete(SecurityUtils.currentSellerId(), productId);
        return ResponseEntity.noContent().build();
    }
}
