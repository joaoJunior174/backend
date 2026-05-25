package com.hackerrank.challenge.model.enums;

public enum OrderStatus {
    PENDING("pending"),
    PENDING_PAYMENT("pending_payment"),
    PROCESSING("processing"),
    COMPLETE("complete"),
    CLOSED("closed"),
    CANCELED("canceled"),
    HOLDED("holded"),
    PAYMENT_REVIEW("payment_review"),
    FRAUD("fraud");

    private final String code;

    OrderStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
