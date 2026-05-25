package com.sellerdashboard.mapper;

import com.sellerdashboard.model.ApiClient;
import com.sellerdashboard.model.ApiClientCreatedResponse;
import com.sellerdashboard.model.ApiClientResponse;
import com.sellerdashboard.util.ApiScopeUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ApiClientMapper {

    @Mapping(target = "scopes", expression = "java(toApiScopes(client.getScopes()))")
    ApiClientResponse toResponse(ApiClient client);

    @Mapping(target = "scopes", expression = "java(toApiScopes(client.getScopes()))")
    @Mapping(target = "clientSecret", ignore = true)
    ApiClientCreatedResponse toCreatedResponse(ApiClient client);

    default List<com.sellerdashboard.model.ApiScope> toApiScopes(String csv) {
        return ApiScopeUtils.fromCsv(csv).stream()
                .map(s -> com.sellerdashboard.model.ApiScope.fromValue(s.name()))
                .toList();
    }
}
