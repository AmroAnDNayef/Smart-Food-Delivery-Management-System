package com.fooddelivery.strategy;

public class ExpressPricing implements PricingStrategy {
    private static final double EXPRESS_FEE_MULTIPLIER = 2.0;

    @Override
    public double calculateFinalPrice(double itemsTotal, double deliveryFee) {
        return itemsTotal + deliveryFee * EXPRESS_FEE_MULTIPLIER;
    }
}
