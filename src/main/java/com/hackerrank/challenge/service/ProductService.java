package com.hackerrank.challenge.service;

import com.hackerrank.challenge.exception.ApiException;
import com.hackerrank.challenge.exception.ResourceNotFoundException;
import com.hackerrank.challenge.mapper.DomainEnumConverter;
import com.hackerrank.challenge.mapper.ProductMapper;
import com.hackerrank.challenge.model.CatalogProduct;
import com.hackerrank.challenge.model.Product;
import com.hackerrank.challenge.model.enums.ProductStatus;
import com.hackerrank.challenge.repository.CatalogProductRepository;
import com.hackerrank.challenge.repository.ProductRepository;
import com.hackerrank.challenge.model.CatalogProductAssignRequest;
import com.hackerrank.challenge.model.ProductCreateRequest;
import com.hackerrank.challenge.model.ProductPageResponse;
import com.hackerrank.challenge.model.ProductResponse;
import com.hackerrank.challenge.model.ProductUpdateRequest;
import com.hackerrank.challenge.specification.ProductSpecification;
import com.hackerrank.challenge.util.PageResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CatalogProductRepository catalogProductRepository;
    private final CatalogService catalogService;
    private final ProductMapper productMapper;
    private final DomainEnumConverter enumConverter;

    @Transactional(readOnly = true)
    public ProductPageResponse list(
            Long sellerId,
            String sku,
            String name,
            com.hackerrank.challenge.model.ProductStatus status,
            Pageable pageable) {
        ProductStatus domainStatus = status == null ? null : enumConverter.toDomain(status);
        Page<Product> page = productRepository.findAll(
                ProductSpecification.withSellerFilter(sellerId, sku, name, domainStatus),
                pageable);
        return mapPage(page);
    }

    @Transactional(readOnly = true)
    public ProductPageResponse listByCatalog(
            Long sellerId,
            Long catalogId,
            String sku,
            String name,
            com.hackerrank.challenge.model.ProductStatus status,
            Pageable pageable) {
        catalogService.findOwned(sellerId, catalogId);
        ProductStatus domainStatus = status == null ? null : enumConverter.toDomain(status);
        Page<Product> page = productRepository.findAll(
                ProductSpecification.withFilter(sellerId, catalogId, sku, name, domainStatus),
                pageable);
        return mapPage(page);
    }

    @Transactional
    public ProductResponse create(Long sellerId, ProductCreateRequest request) {
        if (productRepository.existsBySellerIdAndSku(sellerId, request.getSku())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "SKU already exists for seller");
        }
        Product product = productMapper.toEntity(request);
        product.setSellerId(sellerId);
        Product saved = productRepository.save(product);
        log.info("Product created: id={}, sku={}, sellerId={}", saved.getId(), saved.getSku(), sellerId);
        return productMapper.toResponse(saved, List.of());
    }

    @Transactional
    public void assignToCatalog(Long sellerId, Long catalogId, CatalogProductAssignRequest request) {
        catalogService.findOwned(sellerId, catalogId);
        List<Long> productIds = normalizeProductIds(request.getProductIds());
        if (productIds.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "productIds must not be empty");
        }
        for (Long productId : productIds) {
            Product product = findOwned(sellerId, productId);
            linkProductToCatalog(catalogId, product.getId());
        }
        log.info("Products assigned to catalog: catalogId={}, productIds={}, sellerId={}",
                catalogId, productIds, sellerId);
    }

    private List<Long> normalizeProductIds(List<Long> productIds) {
        if (productIds == null) {
            return List.of();
        }
        return productIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private void linkProductToCatalog(Long catalogId, Long productId) {
        if (!catalogProductRepository.existsByCatalogIdAndProductId(catalogId, productId)) {
            catalogProductRepository.saveAndFlush(new CatalogProduct(catalogId, productId));
        }
    }

    @Transactional
    public void unassignFromCatalog(Long sellerId, Long catalogId, Long productId) {
        catalogService.findOwned(sellerId, catalogId);
        findOwned(sellerId, productId);
        if (!catalogProductRepository.existsByCatalogIdAndProductId(catalogId, productId)) {
            throw new ResourceNotFoundException("Product is not assigned to catalog");
        }
        int deleted = catalogProductRepository.deleteByCatalogIdAndProductId(catalogId, productId);
        if (deleted == 0) {
            throw new ResourceNotFoundException("Product is not assigned to catalog");
        }
        catalogProductRepository.flush();
        log.info("Product unassigned from catalog: catalogId={}, productId={}, sellerId={}",
                catalogId, productId, sellerId);
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long sellerId, Long productId) {
        Product product = findOwned(sellerId, productId);
        List<Long> catalogIds = catalogProductRepository.findCatalogIdsByProductId(productId);
        return productMapper.toResponse(product, catalogIds);
    }

    @Transactional
    public ProductResponse update(Long sellerId, Long productId, ProductUpdateRequest request) {
        Product product = findOwned(sellerId, productId);
        productMapper.update(product, request);
        Product saved = productRepository.save(product);
        List<Long> catalogIds = catalogProductRepository.findCatalogIdsByProductId(productId);
        return productMapper.toResponse(saved, catalogIds);
    }

    @Transactional
    public void delete(Long sellerId, Long productId) {
        findOwned(sellerId, productId);
        catalogProductRepository.deleteByProductId(productId);
        productRepository.deleteById(productId);
    }

    private Product findOwned(Long sellerId, Long productId) {
        return productRepository.findByIdAndSellerId(productId, sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    private ProductPageResponse mapPage(Page<Product> page) {
        List<Long> productIds = page.getContent().stream().map(Product::getId).toList();
        Map<Long, List<Long>> catalogIdsByProduct = loadCatalogIds(productIds);
        return PageResponses.map(page, product -> {
            List<Long> catalogIds = catalogIdsByProduct.getOrDefault(product.getId(), List.of());
            return productMapper.toResponse(product, catalogIds);
        }, pageSetter());
    }

    private Map<Long, List<Long>> loadCatalogIds(List<Long> productIds) {
        if (productIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, List<Long>> result = new HashMap<>();
        for (Long productId : productIds) {
            result.put(productId, catalogProductRepository.findCatalogIdsByProductId(productId));
        }
        return result;
    }

    private PageResponses.PageSetter<ProductResponse, ProductPageResponse> pageSetter() {
        return new PageResponses.PageSetter<>() {
            @Override
            public ProductPageResponse create() {
                return new ProductPageResponse();
            }

            @Override
            public void setContent(ProductPageResponse target, List<ProductResponse> content) {
                target.setContent(content);
            }

            @Override
            public void setPage(ProductPageResponse target, int page) {
                target.setPage(page);
            }

            @Override
            public void setSize(ProductPageResponse target, int size) {
                target.setSize(size);
            }

            @Override
            public void setTotalElements(ProductPageResponse target, long totalElements) {
                target.setTotalElements(totalElements);
            }

            @Override
            public void setTotalPages(ProductPageResponse target, int totalPages) {
                target.setTotalPages(totalPages);
            }
        };
    }
}
