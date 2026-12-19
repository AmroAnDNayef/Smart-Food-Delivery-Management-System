package com.fooddelivery.strategy;

public class PromotionalPricing implements PricingStrategy {
    private final double discountPercent;

    public PromotionalPricing(double discountPercent) {
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        }
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateFinalPrice(double itemsTotal, double deliveryFee) {
        double discounted = itemsTotal - itemsTotal * discountPercent / 100;
        return discounted + deliveryFee;
    }
}
