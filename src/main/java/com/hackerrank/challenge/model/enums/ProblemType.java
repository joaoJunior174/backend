package com.hackerrank.challenge.model.enums;

import lombok.Getter;

@Getter
public enum ProblemType {
    PAYMENT_ISSUE(1),
    WRONG_ITEM(2),
    OVERCHARGE(3),
    PRODUCT_NOT_FOUND(4),
    OUT_OF_STOCK(5),
    OTHER(6);

    private final int priority;

    ProblemType(int priority) {
        this.priority = priority;
    }
}
