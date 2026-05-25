package com.hackerrank.challenge.mapper;

import com.hackerrank.challenge.model.ApiClient;
import com.hackerrank.challenge.model.ApiClientCreatedResponse;
import com.hackerrank.challenge.model.ApiClientResponse;
import com.hackerrank.challenge.util.ApiScopeUtils;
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

    default List<com.hackerrank.challenge.model.ApiScope> toApiScopes(String csv) {
        return ApiScopeUtils.fromCsv(csv).stream()
                .map(s -> com.hackerrank.challenge.model.ApiScope.fromValue(s.name()))
                .toList();
    }
}
