package com.hackerrank.challenge.repository;

import com.hackerrank.challenge.model.SellerAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SellerAccountRepository extends JpaRepository<SellerAccount, Long> {

    Optional<SellerAccount> findByUsernameAndActiveTrue(String username);
}
