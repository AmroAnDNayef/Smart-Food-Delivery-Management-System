    package com.fooddelivery.strategy;

    public interface PricingStrategy {
        double calculateFinalPrice(double itemsTotal, double deliveryFee);
    }
