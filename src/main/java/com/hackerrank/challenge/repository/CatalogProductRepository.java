package com.hackerrank.challenge.repository;

import com.hackerrank.challenge.model.CatalogProduct;
import com.hackerrank.challenge.model.CatalogProductId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CatalogProductRepository extends JpaRepository<CatalogProduct, CatalogProductId> {

    boolean existsByCatalogIdAndProductId(Long catalogId, Long productId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM CatalogProduct cp WHERE cp.catalogId = :catalogId AND cp.productId = :productId")
    int deleteByCatalogIdAndProductId(@Param("catalogId") Long catalogId, @Param("productId") Long productId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM CatalogProduct cp WHERE cp.catalogId = :catalogId")
    void deleteByCatalogId(@Param("catalogId") Long catalogId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM CatalogProduct cp WHERE cp.productId = :productId")
    void deleteByProductId(@Param("productId") Long productId);

    List<CatalogProduct> findByCatalogId(Long catalogId);

    List<CatalogProduct> findByProductId(Long productId);

    @Query("SELECT cp.catalogId FROM CatalogProduct cp WHERE cp.productId = :productId")
    List<Long> findCatalogIdsByProductId(@Param("productId") Long productId);

    @Query("SELECT cp.productId FROM CatalogProduct cp WHERE cp.productId IN :productIds")
    List<Long> findProductIdsByProductIdIn(@Param("productIds") Collection<Long> productIds);

    @Query("SELECT cp.productId FROM CatalogProduct cp WHERE cp.catalogId = :catalogId AND cp.productId IN :productIds")
    List<Long> findAssignedProductIds(@Param("catalogId") Long catalogId, @Param("productIds") Collection<Long> productIds);
}
