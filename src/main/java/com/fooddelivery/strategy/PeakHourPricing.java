package com.fooddelivery.strategy;

public class PeakHourPricing implements  PricingStrategy{
    @Override
    public double calculateFinalPrice(double itemsTotal, double deliveryFee) {
        return itemsTotal + deliveryFee * 1.5;
    }
}
