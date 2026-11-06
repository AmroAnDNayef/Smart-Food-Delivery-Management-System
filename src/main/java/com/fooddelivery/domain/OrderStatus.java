package com.fooddelivery.domain;

public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PREPARING,
    READY,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED;

    public boolean canMoveTo(OrderStatus next) {
        switch (this) {
            case PENDING:
                return next == CONFIRMED || next == CANCELLED;
            case CONFIRMED:
                return next == PREPARING;
            case PREPARING:
                return next == READY;
            case READY:
                return next == OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY:
                return next == DELIVERED;
            default:
                return false;
        }
    }
}