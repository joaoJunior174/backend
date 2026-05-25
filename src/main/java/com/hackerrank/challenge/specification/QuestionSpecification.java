package com.hackerrank.challenge.specification;

import com.hackerrank.challenge.model.BuyerQuestion;
import com.hackerrank.challenge.model.enums.ProblemType;
import com.hackerrank.challenge.model.enums.QuestionStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class QuestionSpecification {

    private QuestionSpecification() {
    }

    public static Specification<BuyerQuestion> withFilter(
            Long orderId,
            QuestionStatus status,
            ProblemType problemType) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("orderId"), orderId));
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (problemType != null) {
                predicates.add(cb.equal(root.get("problemType"), problemType));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
