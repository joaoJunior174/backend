package com.sellerdashboard.mapper;

import com.sellerdashboard.model.enums.CatalogStatus;
import com.sellerdashboard.model.enums.OrderState;
import com.sellerdashboard.model.enums.OrderStatus;
import com.sellerdashboard.model.enums.ProblemType;
import com.sellerdashboard.model.enums.ProductStatus;
import com.sellerdashboard.model.enums.QuestionStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DomainEnumConverter {

    public OrderStatus toDomainOrderStatus(com.sellerdashboard.model.OrderStatus status) {
        if (status == null) {
            return null;
        }
        return OrderStatus.valueOf(status.name().toUpperCase());
    }

    public OrderState toDomainOrderState(com.sellerdashboard.model.OrderState state) {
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

    public com.sellerdashboard.model.OrderStatus toApi(OrderStatus status) {
        return com.sellerdashboard.model.OrderStatus.fromValue(status.getCode());
    }

    public com.sellerdashboard.model.OrderState toApi(OrderState state) {
        return com.sellerdashboard.model.OrderState.fromValue(state.getCode());
    }

    public ProblemType toDomain(com.sellerdashboard.model.ProblemType type) {
        return ProblemType.valueOf(type.name());
    }

    public com.sellerdashboard.model.ProblemType toApi(ProblemType type) {
        return com.sellerdashboard.model.ProblemType.fromValue(type.name());
    }

    public QuestionStatus toDomain(com.sellerdashboard.model.QuestionStatus status) {
        return QuestionStatus.valueOf(status.name());
    }

    public com.sellerdashboard.model.QuestionStatus toApi(QuestionStatus status) {
        return com.sellerdashboard.model.QuestionStatus.fromValue(status.name());
    }

    public ProductStatus toDomain(com.sellerdashboard.model.ProductStatus status) {
        return ProductStatus.valueOf(status.name());
    }

    public com.sellerdashboard.model.ProductStatus toApi(ProductStatus status) {
        return com.sellerdashboard.model.ProductStatus.fromValue(status.name());
    }

    public CatalogStatus toDomain(com.sellerdashboard.model.CatalogStatus status) {
        if (status == null) {
            return null;
        }
        return CatalogStatus.valueOf(status.name());
    }

    public com.sellerdashboard.model.CatalogStatus toApi(CatalogStatus status) {
        return com.sellerdashboard.model.CatalogStatus.fromValue(status.name());
    }

    public List<OrderStatus> toDomainOrderStatuses(List<com.sellerdashboard.model.OrderStatus> statuses) {
        if (statuses == null) {
            return List.of();
        }
        return statuses.stream().map(this::toDomainOrderStatus).toList();
    }

    public List<OrderState> toDomainOrderStates(List<com.sellerdashboard.model.OrderState> states) {
        if (states == null) {
            return List.of();
        }
        return states.stream().map(this::toDomainOrderState).toList();
    }
}
