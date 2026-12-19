package com.fooddelivery.strategy;

public class NormalPricing implements PricingStrategy {
    @Override
    public double calculateFinalPrice(double itemsTotal, double deliveryFee) {
        return itemsTotal + deliveryFee;
    }
}
