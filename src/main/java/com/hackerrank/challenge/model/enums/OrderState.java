package com.hackerrank.challenge.model.enums;

public enum OrderState {
    NEW("new"),
    PENDING_PAYMENT("pending_payment"),
    PROCESSING("processing"),
    COMPLETE("complete"),
    CLOSED("closed"),
    CANCELED("canceled"),
    HOLDED("holded"),
    PAYMENT_REVIEW("payment_review");

    private final String code;

    OrderState(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
