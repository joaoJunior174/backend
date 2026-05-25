package com.hackerrank.challenge.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;

public final class PageableUtils {

    private PageableUtils() {
    }

    public static Pageable of(Integer page, Integer size, List<String> sortParams) {
        int pageNumber = page == null ? 0 : page;
        int pageSize = size == null ? 20 : size;
        List<String> normalizedSort = normalizeSortParams(sortParams);
        if (normalizedSort.isEmpty()) {
            return PageRequest.of(pageNumber, pageSize);
        }
        List<Sort.Order> orders = new ArrayList<>();
        for (String sortParam : normalizedSort) {
            if (sortParam == null || sortParam.isBlank()) {
                continue;
            }
            String[] parts = sortParam.split(",", 2);
            String property = parts[0].trim();
            Sort.Direction direction = parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            orders.add(new Sort.Order(direction, property));
        }
        if (orders.isEmpty()) {
            return PageRequest.of(pageNumber, pageSize);
        }
        return PageRequest.of(pageNumber, pageSize, Sort.by(orders));
    }

    /**
     * Spring MVC splits {@code sort=createdAt,desc} into two list entries ({@code createdAt} and
     * {@code desc}). Rejoin property + direction pairs before building {@link Sort}.
     */
    static List<String> normalizeSortParams(List<String> sortParams) {
        if (sortParams == null || sortParams.isEmpty()) {
            return List.of();
        }
        List<String> merged = new ArrayList<>();
        for (int i = 0; i < sortParams.size(); i++) {
            String part = sortParams.get(i);
            if (part == null || part.isBlank()) {
                continue;
            }
            String trimmed = part.trim();
            if (trimmed.contains(",")) {
                merged.add(trimmed);
                continue;
            }
            if (i + 1 < sortParams.size()) {
                String next = sortParams.get(i + 1);
                if (next != null && isDirectionOnly(next.trim())) {
                    merged.add(trimmed + "," + next.trim());
                    i++;
                    continue;
                }
            }
            merged.add(trimmed);
        }
        return merged;
    }

    private static boolean isDirectionOnly(String value) {
        return "asc".equalsIgnoreCase(value) || "desc".equalsIgnoreCase(value);
    }
}
