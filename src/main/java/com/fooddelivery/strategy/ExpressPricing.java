package com.fooddelivery.strategy;

public class ExpressPricing implements PricingStrategy{
    @Override
    public double calculateFinalPrice(double itemsTotal, double deliveryFee) {
        return itemsTotal + deliveryFee * 2;
    }
}
