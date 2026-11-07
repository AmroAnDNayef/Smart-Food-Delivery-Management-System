package com.fooddelivery.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class PricingStrategyTest {
    private static final double ITEMS = 100.0;
    private static final double FEE = 10.0;
    private static final double DELTA = 0.001;

    // ---------- Normal pricing ----------

    @Test
    void normalPricingAddsDeliveryFee() {
        assertEquals(110.0, new NormalPricing().calculateFinalPrice(ITEMS, FEE), DELTA);
    }

    @Test
    void normalPricingWithNoDeliveryFeeEqualsItemsTotal() {
        assertEquals(ITEMS, new NormalPricing().calculateFinalPrice(ITEMS, 0), DELTA);
    }

    // ---------- Peak-hour pricing ----------

    @Test
    void peakHourPricingMultipliesDeliveryFeeByOnePointFive() {
        assertEquals(115.0, new PeakHourPricing().calculateFinalPrice(ITEMS, FEE), DELTA);
    }

    @Test
    void peakHourPricingDoesNotChangeItemsTotal() {
        assertEquals(ITEMS, new PeakHourPricing().calculateFinalPrice(ITEMS, 0), DELTA);
    }

    // ---------- Express pricing ----------

    @Test
    void expressPricingDoublesDeliveryFee() {
        assertEquals(120.0, new ExpressPricing().calculateFinalPrice(ITEMS, FEE), DELTA);
    }

    @Test
    void expressPricingWithNoDeliveryFeeEqualsItemsTotal() {
        assertEquals(ITEMS, new ExpressPricing().calculateFinalPrice(ITEMS, 0), DELTA);
    }

    // ---------- Promotional pricing ----------

    @Test
    void promotionalPricingAppliesPercentageDiscountToItems() {
        // 100 - 20% = 80, plus fee 10 = 90
        assertEquals(90.0, new PromotionalPricing(20).calculateFinalPrice(ITEMS, FEE), DELTA);
    }

    @Test
    void promotionalPricingDoesNotDiscountTheDeliveryFee() {
        // 50% off 100 = 50, fee stays 10
        assertEquals(60.0, new PromotionalPricing(50).calculateFinalPrice(ITEMS, FEE), DELTA);
    }

    @Test
    void zeroPercentDiscountEqualsNormalPricing() {
        assertEquals(110.0, new PromotionalPricing(0).calculateFinalPrice(ITEMS, FEE), DELTA);
    }

    @Test
    void hundredPercentDiscountLeavesOnlyDeliveryFee() {
        assertEquals(FEE, new PromotionalPricing(100).calculateFinalPrice(ITEMS, FEE), DELTA);
    }

    @Test
    void negativeDiscountIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new PromotionalPricing(-1));
    }

    @Test
    void discountAboveHundredIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new PromotionalPricing(100.5));
    }

    // ---------- Strategy pattern: different strategies, same call ----------

    @Test
    void differentStrategiesGiveDifferentFinalPrices() {
        List<PricingStrategy> strategies = Arrays.asList(
                new NormalPricing(), new PeakHourPricing(), new ExpressPricing());

        double normal = strategies.get(0).calculateFinalPrice(ITEMS, FEE);
        double peak = strategies.get(1).calculateFinalPrice(ITEMS, FEE);
        double express = strategies.get(2).calculateFinalPrice(ITEMS, FEE);

        assertTrue(normal < peak);
        assertTrue(peak < express);
    }

    @Test
    void promotionalPricingIsCheaperThanNormalPricing() {
        PricingStrategy promo = new PromotionalPricing(10);
        PricingStrategy normal = new NormalPricing();

        assertTrue(promo.calculateFinalPrice(ITEMS, FEE) < normal.calculateFinalPrice(ITEMS, FEE));
    }
}