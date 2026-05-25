package com.hackerrank.challenge.util;

import com.hackerrank.challenge.model.enums.ApiScope;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public final class ApiScopeUtils {

    private ApiScopeUtils() {
    }

    public static String toCsv(List<ApiScope> scopes) {
        return scopes.stream().map(Enum::name).collect(Collectors.joining(","));
    }

    public static List<ApiScope> fromCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(ApiScope::valueOf)
                .toList();
    }
}
