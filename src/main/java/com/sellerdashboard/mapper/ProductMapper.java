package com.sellerdashboard.mapper;

import com.sellerdashboard.model.Product;
import com.sellerdashboard.model.ProductCreateRequest;
import com.sellerdashboard.model.ProductResponse;
import com.sellerdashboard.model.ProductUpdateRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", uses = DomainEnumConverter.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {

    @Mapping(target = "catalogIds", ignore = true)
    ProductResponse toResponse(Product product);

    default ProductResponse toResponse(Product product, List<Long> catalogIds) {
        ProductResponse response = toResponse(product);
        response.setCatalogIds(catalogIds);
        return response;
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sellerId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", source = "status", defaultExpression = "java(com.sellerdashboard.model.enums.ProductStatus.ENABLED)")
    Product toEntity(ProductCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sellerId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(@MappingTarget Product product, ProductUpdateRequest request);
}
