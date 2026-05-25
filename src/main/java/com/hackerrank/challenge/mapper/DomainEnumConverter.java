package com.hackerrank.challenge.mapper;

import com.hackerrank.challenge.model.enums.CatalogStatus;
import com.hackerrank.challenge.model.enums.OrderState;
import com.hackerrank.challenge.model.enums.OrderStatus;
import com.hackerrank.challenge.model.enums.ProblemType;
import com.hackerrank.challenge.model.enums.ProductStatus;
import com.hackerrank.challenge.model.enums.QuestionStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DomainEnumConverter {

    public OrderStatus toDomainOrderStatus(com.hackerrank.challenge.model.OrderStatus status) {
        if (status == null) {
            return null;
        }
        return OrderStatus.valueOf(status.name().toUpperCase());
    }

    public OrderState toDomainOrderState(com.hackerrank.challenge.model.OrderState state) {
        if (state == null) {
            return null;
        }
        return switch (state) {
            case NEW -> OrderState.NEW;
            case PENDING_PAYMENT -> OrderState.PENDING_PAYMENT;
            case PROCESSING -> OrderState.PROCESSING;
            case COMPLETE -> OrderState.COMPLETE;
            case CLOSED -> OrderState.CLOSED;
            case CANCELED -> OrderState.CANCELED;
            case HOLDED -> OrderState.HOLDED;
            case PAYMENT_REVIEW -> OrderState.PAYMENT_REVIEW;
        };
    }

    public com.hackerrank.challenge.model.OrderStatus toApi(OrderStatus status) {
        return com.hackerrank.challenge.model.OrderStatus.fromValue(status.getCode());
    }

    public com.hackerrank.challenge.model.OrderState toApi(OrderState state) {
        return com.hackerrank.challenge.model.OrderState.fromValue(state.getCode());
    }

    public ProblemType toDomain(com.hackerrank.challenge.model.ProblemType type) {
        return ProblemType.valueOf(type.name());
    }

    public com.hackerrank.challenge.model.ProblemType toApi(ProblemType type) {
        return com.hackerrank.challenge.model.ProblemType.fromValue(type.name());
    }

    public QuestionStatus toDomain(com.hackerrank.challenge.model.QuestionStatus status) {
        return QuestionStatus.valueOf(status.name());
    }

    public com.hackerrank.challenge.model.QuestionStatus toApi(QuestionStatus status) {
        return com.hackerrank.challenge.model.QuestionStatus.fromValue(status.name());
    }

    public ProductStatus toDomain(com.hackerrank.challenge.model.ProductStatus status) {
        return ProductStatus.valueOf(status.name());
    }

    public com.hackerrank.challenge.model.ProductStatus toApi(ProductStatus status) {
        return com.hackerrank.challenge.model.ProductStatus.fromValue(status.name());
    }

    public CatalogStatus toDomain(com.hackerrank.challenge.model.CatalogStatus status) {
        if (status == null) {
            return null;
        }
        return CatalogStatus.valueOf(status.name());
    }

    public com.hackerrank.challenge.model.CatalogStatus toApi(CatalogStatus status) {
        return com.hackerrank.challenge.model.CatalogStatus.fromValue(status.name());
    }

    public List<OrderStatus> toDomainOrderStatuses(List<com.hackerrank.challenge.model.OrderStatus> statuses) {
        if (statuses == null) {
            return List.of();
        }
        return statuses.stream().map(this::toDomainOrderStatus).toList();
    }

    public List<OrderState> toDomainOrderStates(List<com.hackerrank.challenge.model.OrderState> states) {
        if (states == null) {
            return List.of();
        }
        return states.stream().map(this::toDomainOrderState).toList();
    }
}
