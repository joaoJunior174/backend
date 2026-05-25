package com.hackerrank.challenge.service;

import com.hackerrank.challenge.exception.ResourceNotFoundException;
import com.hackerrank.challenge.mapper.CatalogMapper;
import com.hackerrank.challenge.mapper.DomainEnumConverter;
import com.hackerrank.challenge.model.Catalog;
import com.hackerrank.challenge.repository.CatalogProductRepository;
import com.hackerrank.challenge.repository.CatalogRepository;
import com.hackerrank.challenge.model.CatalogCreateRequest;
import com.hackerrank.challenge.model.CatalogPageResponse;
import com.hackerrank.challenge.model.CatalogResponse;
import com.hackerrank.challenge.model.CatalogUpdateRequest;
import com.hackerrank.challenge.specification.CatalogSpecification;
import com.hackerrank.challenge.util.PageResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogService {

    private final CatalogRepository catalogRepository;
    private final CatalogProductRepository catalogProductRepository;
    private final CatalogMapper catalogMapper;
    private final DomainEnumConverter enumConverter;

    @Transactional(readOnly = true)
    public CatalogPageResponse list(
            Long sellerId,
            String name,
            com.hackerrank.challenge.model.CatalogStatus status,
            Pageable pageable) {
        Specification<Catalog> spec = CatalogSpecification.withFilter(
                sellerId, name, status == null ? null : enumConverter.toDomain(status));
        Page<Catalog> page = catalogRepository.findAll(spec, pageable);
        return PageResponses.map(page, catalogMapper::toResponse, new PageResponses.PageSetter<>() {
            @Override
            public CatalogPageResponse create() {
                return new CatalogPageResponse();
            }

            @Override
            public void setContent(CatalogPageResponse target, java.util.List<CatalogResponse> content) {
                target.setContent(content);
            }

            @Override
            public void setPage(CatalogPageResponse target, int page) {
                target.setPage(page);
            }

            @Override
            public void setSize(CatalogPageResponse target, int size) {
                target.setSize(size);
            }

            @Override
            public void setTotalElements(CatalogPageResponse target, long totalElements) {
                target.setTotalElements(totalElements);
            }

            @Override
            public void setTotalPages(CatalogPageResponse target, int totalPages) {
                target.setTotalPages(totalPages);
            }
        });
    }

    @Transactional
    public CatalogResponse create(Long sellerId, CatalogCreateRequest request) {
        Catalog catalog = catalogMapper.toEntity(request);
        catalog.setSellerId(sellerId);
        Catalog saved = catalogRepository.save(catalog);
        log.info("Catalog created: id={}, name={}, sellerId={}", saved.getId(), saved.getName(), sellerId);
        return catalogMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CatalogResponse get(Long sellerId, Long catalogId) {
        return catalogMapper.toResponse(findOwned(sellerId, catalogId));
    }

    @Transactional
    public CatalogResponse update(Long sellerId, Long catalogId, CatalogUpdateRequest request) {
        Catalog catalog = findOwned(sellerId, catalogId);
        catalogMapper.update(catalog, request);
        return catalogMapper.toResponse(catalogRepository.save(catalog));
    }

    @Transactional
    public void delete(Long sellerId, Long catalogId) {
        Catalog catalog = findOwned(sellerId, catalogId);
        catalogProductRepository.deleteByCatalogId(catalogId);
        catalogRepository.delete(catalog);
        log.info("Catalog deleted: id={}, name={}, sellerId={}", catalog.getId(), catalog.getName(), sellerId);
    }

    public Catalog findOwned(Long sellerId, Long catalogId) {
        return catalogRepository.findByIdAndSellerId(catalogId, sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Catalog not found"));
    }
}
