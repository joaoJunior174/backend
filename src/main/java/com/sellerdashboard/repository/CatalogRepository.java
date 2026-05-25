package com.sellerdashboard.repository;

import com.sellerdashboard.model.Catalog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface CatalogRepository extends JpaRepository<Catalog, Long>, JpaSpecificationExecutor<Catalog> {

    Optional<Catalog> findByIdAndSellerId(Long id, Long sellerId);

    Optional<Catalog> findBySellerIdAndNameIgnoreCase(Long sellerId, String name);
}
