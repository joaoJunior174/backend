package com.hackerrank.challenge.specification;

import com.hackerrank.challenge.model.CatalogProduct;
import com.hackerrank.challenge.model.Product;
import com.hackerrank.challenge.model.enums.ProductStatus;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ProductSpecification {

    private ProductSpecification() {
    }

    public static Specification<Product> withSellerFilter(
            Long sellerId,
            String sku,
            String name,
            ProductStatus status) {
        return withFilter(sellerId, null, sku, name, status);
    }

    public static Specification<Product> withFilter(
            Long sellerId,
            Long catalogId,
            String sku,
            String name,
            ProductStatus status) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("sellerId"), sellerId));
            if (catalogId != null) {
                Subquery<Long> subquery = query.subquery(Long.class);
                var cpRoot = subquery.from(CatalogProduct.class);
                subquery.select(cpRoot.get("productId"))
                        .where(cb.equal(cpRoot.get("catalogId"), catalogId));
                predicates.add(root.get("id").in(subquery));
            }
            if (sku != null && !sku.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("sku")), "%" + sku.toLowerCase() + "%"));
            }
            if (name != null && !name.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
