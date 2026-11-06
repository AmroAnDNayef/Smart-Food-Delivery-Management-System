package com.fooddelivery.service;

public class DeliveryFeeCalculator {
    private final double baseFee;
    private final double feePerUnit;

    public DeliveryFeeCalculator(double baseFee, double feePerUnit) {
        if (baseFee < 0 || feePerUnit < 0) {
            throw new IllegalArgumentException("Fees cannot be negative");
        }
        this.baseFee = baseFee;
        this.feePerUnit = feePerUnit;
    }

    public double calculate(double distance) {
        if (distance < 0) {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        return baseFee + distance * feePerUnit;
    }
}
