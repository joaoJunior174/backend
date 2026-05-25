package com.sellerdashboard.repository;

import com.sellerdashboard.model.SellerAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SellerAccountRepository extends JpaRepository<SellerAccount, Long> {

    Optional<SellerAccount> findByUsernameAndActiveTrue(String username);
}
