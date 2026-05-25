package com.sellerdashboard.specification;

import com.sellerdashboard.model.SalesOrder;
import com.sellerdashboard.model.enums.OrderState;
import com.sellerdashboard.model.enums.OrderStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class OrderSpecification {

    private OrderSpecification() {
    }

    public static Specification<SalesOrder> withFilter(
            Long sellerId,
            List<OrderStatus> statuses,
            List<OrderState> states,
            String incrementId,
            String buyerEmail,
            LocalDateTime createdFrom,
            LocalDateTime createdTo) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("sellerId"), sellerId));

            if (statuses != null && !statuses.isEmpty()) {
                predicates.add(root.get("status").in(statuses));
            }
            if (states != null && !states.isEmpty()) {
                predicates.add(root.get("state").in(states));
            }
            if (incrementId != null && !incrementId.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("incrementId")), "%" + incrementId.toLowerCase() + "%"));
            }
            if (buyerEmail != null && !buyerEmail.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("customerEmail")), "%" + buyerEmail.toLowerCase() + "%"));
            }
            if (createdFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom));
            }
            if (createdTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), createdTo));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
