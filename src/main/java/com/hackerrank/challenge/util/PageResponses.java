package com.hackerrank.challenge.util;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public final class PageResponses {

    private PageResponses() {
    }

    public static <E, R, P> P map(Page<E> page, Function<E, R> mapper, PageSetter<R, P> setter) {
        List<R> content = page.getContent().stream().map(mapper).toList();
        P response = setter.create();
        setter.setContent(response, content);
        setter.setPage(response, page.getNumber());
        setter.setSize(response, page.getSize());
        setter.setTotalElements(response, page.getTotalElements());
        setter.setTotalPages(response, page.getTotalPages());
        return response;
    }

    public interface PageSetter<R, P> {
        P create();

        void setContent(P target, List<R> content);

        void setPage(P target, int page);

        void setSize(P target, int size);

        void setTotalElements(P target, long totalElements);

        void setTotalPages(P target, int totalPages);
    }
}
