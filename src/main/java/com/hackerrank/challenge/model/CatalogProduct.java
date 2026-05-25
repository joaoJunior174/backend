package com.hackerrank.challenge.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "catalog_product")
@IdClass(CatalogProductId.class)
public class CatalogProduct {

    @Id
    @Column(name = "catalog_id", nullable = false)
    private Long catalogId;

    @Id
    @Column(name = "product_id", nullable = false)
    private Long productId;

    public CatalogProduct(Long catalogId, Long productId) {
        this.catalogId = catalogId;
        this.productId = productId;
    }
}
