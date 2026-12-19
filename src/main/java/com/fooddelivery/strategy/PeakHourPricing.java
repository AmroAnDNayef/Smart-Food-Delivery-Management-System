package com.fooddelivery.strategy;

public class PeakHourPricing implements PricingStrategy {
    private static final double PEAK_FEE_MULTIPLIER = 1.5;

    @Override
    public double calculateFinalPrice(double itemsTotal, double deliveryFee) {
        return itemsTotal + deliveryFee * PEAK_FEE_MULTIPLIER;
    }
}
