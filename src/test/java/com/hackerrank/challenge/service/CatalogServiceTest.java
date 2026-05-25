package com.hackerrank.challenge.service;

import com.hackerrank.challenge.mapper.CatalogMapper;
import com.hackerrank.challenge.mapper.DomainEnumConverter;
import com.hackerrank.challenge.model.Catalog;
import com.hackerrank.challenge.repository.CatalogProductRepository;
import com.hackerrank.challenge.repository.CatalogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private CatalogRepository catalogRepository;
    @Mock
    private CatalogProductRepository catalogProductRepository;
    @Mock
    private CatalogMapper catalogMapper;
    @Mock
    private DomainEnumConverter enumConverter;
    @InjectMocks
    private CatalogService catalogService;

    @Test
    void deleteCatalogRemovesProductAssociations() {
        Long sellerId = 1001L;
        Long catalogId = 3L;
        Catalog catalog = new Catalog();
        catalog.setId(catalogId);
        catalog.setSellerId(sellerId);
        when(catalogRepository.findByIdAndSellerId(catalogId, sellerId)).thenReturn(Optional.of(catalog));

        catalogService.delete(sellerId, catalogId);

        verify(catalogProductRepository).deleteByCatalogId(catalogId);
        verify(catalogRepository).delete(catalog);
    }
}
