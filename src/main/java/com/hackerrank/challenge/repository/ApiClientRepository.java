package com.hackerrank.challenge.repository;

import com.hackerrank.challenge.model.ApiClient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApiClientRepository extends JpaRepository<ApiClient, Long> {

    Optional<ApiClient> findByClientKey(String clientKey);

    List<ApiClient> findBySellerIdOrderByCreatedAtDesc(Long sellerId);

    Optional<ApiClient> findByIdAndSellerId(Long id, Long sellerId);
}
