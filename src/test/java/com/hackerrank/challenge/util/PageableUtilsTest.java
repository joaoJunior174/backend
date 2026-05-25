package com.hackerrank.challenge.util;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PageableUtilsTest {

    @Test
    void mergesPropertyAndDirectionWhenSpringSplitsComma() {
        Pageable pageable = PageableUtils.of(0, 10, List.of("createdAt", "desc"));

        assertThat(pageable.getSort().getOrderFor("createdAt").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void keepsSinglePropertyWithoutDirection() {
        Pageable pageable = PageableUtils.of(0, 10, List.of("createdAt"));

        assertThat(pageable.getSort().getOrderFor("createdAt").getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void keepsAlreadyCombinedSortParam() {
        Pageable pageable = PageableUtils.of(0, 10, List.of("entityId,desc"));

        assertThat(pageable.getSort().getOrderFor("entityId").getDirection()).isEqualTo(Sort.Direction.DESC);
    }
}
