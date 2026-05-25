package com.hackerrank.challenge.repository;

import com.hackerrank.challenge.model.BuyerMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BuyerMessageRepository extends JpaRepository<BuyerMessage, Long> {
}
