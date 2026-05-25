package com.hackerrank.challenge.service;

import com.hackerrank.challenge.exception.ApiException;
import com.hackerrank.challenge.mapper.DomainEnumConverter;
import com.hackerrank.challenge.mapper.ProductMapper;
import com.hackerrank.challenge.model.Catalog;
import com.hackerrank.challenge.model.CatalogProduct;
import com.hackerrank.challenge.model.Product;
import com.hackerrank.challenge.repository.CatalogProductRepository;
import com.hackerrank.challenge.repository.ProductRepository;
import com.hackerrank.challenge.model.CatalogProductAssignRequest;
import com.hackerrank.challenge.model.ProductCreateRequest;
import com.hackerrank.challenge.model.ProductResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private CatalogProductRepository catalogProductRepository;
    @Mock
    private CatalogService catalogService;
    @Mock
    private ProductMapper productMapper;
    @Mock
    private DomainEnumConverter enumConverter;
    @InjectMocks
    private ProductService productService;

    @Test
    void createProductWithoutCatalog() {
        Long sellerId = 1001L;
        ProductCreateRequest request = new ProductCreateRequest();
        request.setSku("SKU-NEW");
        request.setName("Produto");
        request.setPrice(BigDecimal.TEN);

        when(productRepository.existsBySellerIdAndSku(sellerId, "SKU-NEW")).thenReturn(false);
        Product entity = new Product();
        when(productMapper.toEntity(request)).thenReturn(entity);
        when(productRepository.save(any())).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(99L);
            return p;
        });
        when(productMapper.toResponse(any(), eq(List.of()))).thenReturn(new ProductResponse());

        productService.create(sellerId, request);

        verify(productRepository).save(entity);
        verify(catalogProductRepository, org.mockito.Mockito.never()).save(any());
    }

    @Test
    void assignProductToCatalog() {
        Long sellerId = 1001L;
        Long catalogId = 2L;
        Long productId = 10L;

        Catalog catalog = new Catalog();
        catalog.setId(catalogId);
        Product product = new Product();
        product.setId(productId);
        product.setSellerId(sellerId);

        when(catalogService.findOwned(sellerId, catalogId)).thenReturn(catalog);
        when(productRepository.findByIdAndSellerId(productId, sellerId)).thenReturn(Optional.of(product));
        CatalogProductAssignRequest request = new CatalogProductAssignRequest();
        request.setProductIds(List.of(productId));

        productService.assignToCatalog(sellerId, catalogId, request);

        verify(catalogProductRepository).saveAndFlush(any(CatalogProduct.class));
    }

    @Test
    void createDuplicateSkuThrows() {
        when(productRepository.existsBySellerIdAndSku(1001L, "SKU-DUP")).thenReturn(true);
        ProductCreateRequest request = new ProductCreateRequest();
        request.setSku("SKU-DUP");
        request.setName("X");
        request.setPrice(BigDecimal.ONE);

        assertThatThrownBy(() -> productService.create(1001L, request))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void deleteProductRemovesCatalogLinks() {
        Long sellerId = 1001L;
        Long productId = 5L;
        Product product = new Product();
        product.setId(productId);
        product.setSellerId(sellerId);
        when(productRepository.findByIdAndSellerId(productId, sellerId)).thenReturn(Optional.of(product));

        productService.delete(sellerId, productId);

        verify(catalogProductRepository).deleteByProductId(productId);
        verify(productRepository).deleteById(productId);
    }
}
