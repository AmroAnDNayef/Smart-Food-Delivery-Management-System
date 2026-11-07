package com.fooddelivery.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;


class PricingStrategyTest {

    private static final double DELTA = 0.0001;


    @Test
    void normalPricingAddsDeliveryFeeOnce() {
        PricingStrategy strategy = new NormalPricing();
        assertEquals(60.0, strategy.calculateFinalPrice(50, 10), DELTA);
    }

    @Test
    void normalPricingWithZeroDeliveryFee() {
        PricingStrategy strategy = new NormalPricing();
        assertEquals(50.0, strategy.calculateFinalPrice(50, 0), DELTA);
    }

    @Test
    void normalPricingWithZeroItemsTotal() {
        PricingStrategy strategy = new NormalPricing();
        assertEquals(10.0, strategy.calculateFinalPrice(0, 10), DELTA);
    }


    @Test
    void peakHourPricingMultipliesDeliveryFeeByOnePointFive() {
        PricingStrategy strategy = new PeakHourPricing();
        assertEquals(65.0, strategy.calculateFinalPrice(50, 10), DELTA);
    }

    @Test
    void peakHourPricingWithZeroDeliveryFee() {
        PricingStrategy strategy = new PeakHourPricing();
        assertEquals(50.0, strategy.calculateFinalPrice(50, 0), DELTA);
    }


    @Test
    void expressPricingDoublesDeliveryFee() {
        PricingStrategy strategy = new ExpressPricing();
        assertEquals(70.0, strategy.calculateFinalPrice(50, 10), DELTA);
    }

    @Test
    void expressPricingWithZeroDeliveryFee() {
        PricingStrategy strategy = new ExpressPricing();
        assertEquals(50.0, strategy.calculateFinalPrice(50, 0), DELTA);
    }


    @Test
    void promotionalPricingAppliesDiscountOnItemsOnly() {
        PricingStrategy strategy = new PromotionalPricing(20);
        assertEquals(90.0, strategy.calculateFinalPrice(100, 10), DELTA);
    }

    @Test
    void promotionalPricingWithZeroDiscountEqualsNormal() {
        PricingStrategy strategy = new PromotionalPricing(0);
        assertEquals(110.0, strategy.calculateFinalPrice(100, 10), DELTA);
    }

    @Test
    void promotionalPricingWithFullDiscountLeavesOnlyDeliveryFee() {
        PricingStrategy strategy = new PromotionalPricing(100);
        assertEquals(10.0, strategy.calculateFinalPrice(100, 10), DELTA);
    }

    @Test
    void promotionalPricingRejectsNegativeDiscount() {
        assertThrows(IllegalArgumentException.class, () -> new PromotionalPricing(-1));
    }

    @Test
    void promotionalPricingRejectsDiscountAboveHundred() {
        assertThrows(IllegalArgumentException.class, () -> new PromotionalPricing(100.01));
    }


    @Test
    void differentStrategiesGiveDifferentPricesForSameInput() {
        double items = 50;
        double fee = 10;

        double normal = new NormalPricing().calculateFinalPrice(items, fee);
        double peak = new PeakHourPricing().calculateFinalPrice(items, fee);
        double express = new ExpressPricing().calculateFinalPrice(items, fee);

        assertEquals(60.0, normal, DELTA);
        assertEquals(65.0, peak, DELTA);
        assertEquals(70.0, express, DELTA);
    }
}