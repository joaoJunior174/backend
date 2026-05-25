package com.hackerrank.challenge.repository;

import com.hackerrank.challenge.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    Optional<Product> findByIdAndSellerId(Long id, Long sellerId);

    boolean existsBySellerIdAndSku(Long sellerId, String sku);

    Optional<Product> findBySellerIdAndSku(Long sellerId, String sku);
}
