package com.hackerrank.challenge.mapper;

import com.hackerrank.challenge.model.Catalog;
import com.hackerrank.challenge.model.CatalogCreateRequest;
import com.hackerrank.challenge.model.CatalogResponse;
import com.hackerrank.challenge.model.CatalogUpdateRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", uses = DomainEnumConverter.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CatalogMapper {

    CatalogResponse toResponse(Catalog catalog);

    @Mapping(target = "status", source = "status", defaultExpression = "java(com.hackerrank.challenge.model.enums.CatalogStatus.ENABLED)")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sellerId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Catalog toEntity(CatalogCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sellerId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(@MappingTarget Catalog catalog, CatalogUpdateRequest request);
}
