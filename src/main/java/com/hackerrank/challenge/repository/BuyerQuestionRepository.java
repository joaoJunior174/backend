package com.hackerrank.challenge.repository;

import com.hackerrank.challenge.model.BuyerQuestion;
import com.hackerrank.challenge.model.enums.QuestionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BuyerQuestionRepository extends JpaRepository<BuyerQuestion, Long>, JpaSpecificationExecutor<BuyerQuestion> {

    List<BuyerQuestion> findByOrderIdAndStatus(Long orderId, QuestionStatus status);

    @Query("""
            SELECT q FROM BuyerQuestion q
            JOIN SalesOrder o ON o.entityId = q.orderId
            WHERE q.status = :status AND o.sellerId = :sellerId
            ORDER BY
              CASE q.problemType
                WHEN com.hackerrank.challenge.model.enums.ProblemType.PAYMENT_ISSUE THEN 1
                WHEN com.hackerrank.challenge.model.enums.ProblemType.WRONG_ITEM THEN 2
                WHEN com.hackerrank.challenge.model.enums.ProblemType.OVERCHARGE THEN 3
                WHEN com.hackerrank.challenge.model.enums.ProblemType.PRODUCT_NOT_FOUND THEN 4
                WHEN com.hackerrank.challenge.model.enums.ProblemType.OUT_OF_STOCK THEN 5
                ELSE 6
              END ASC,
              q.createdAt ASC
            """)
    Page<BuyerQuestion> findOpenBySellerOrderedByPriority(
            @Param("sellerId") Long sellerId,
            @Param("status") QuestionStatus status,
            Pageable pageable);

    Optional<BuyerQuestion> findByIdAndOrderId(Long id, Long orderId);

    @Query("""
            SELECT q FROM BuyerQuestion q
            JOIN SalesOrder o ON o.entityId = q.orderId
            WHERE q.id = :questionId AND o.sellerId = :sellerId
            """)
    Optional<BuyerQuestion> findByIdAndSellerId(@Param("questionId") Long questionId, @Param("sellerId") Long sellerId);
}
