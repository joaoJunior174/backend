package com.sellerdashboard.repository;

import com.sellerdashboard.model.BuyerMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BuyerMessageRepository extends JpaRepository<BuyerMessage, Long> {
}
