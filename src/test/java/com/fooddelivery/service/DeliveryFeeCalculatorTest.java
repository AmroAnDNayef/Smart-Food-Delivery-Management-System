package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link DeliveryFeeCalculator}.
 */
class DeliveryFeeCalculatorTest {

    private static final double DELTA = 0.0001;

    @Test
    void feeIsBaseFeePlusDistanceTimesRate() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator(5, 2);
        // 5 + 3 * 2 = 11
        assertEquals(11.0, calculator.calculate(3), DELTA);
    }

    @Test
    void zeroDistanceReturnsBaseFeeOnly() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator(5, 2);
        assertEquals(5.0, calculator.calculate(0), DELTA);
    }

    @Test
    void zeroRatePerUnitReturnsBaseFeeRegardlessOfDistance() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator(5, 0);
        assertEquals(5.0, calculator.calculate(100), DELTA);
    }

    @Test
    void zeroBaseFeeChargesOnlyByDistance() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator(0, 2);
        assertEquals(7.0, calculator.calculate(3.5), DELTA);
    }

    @Test
    void feeGrowsWithDistance() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator(5, 2);
        assertEquals(true, calculator.calculate(10) > calculator.calculate(5));
    }

    @Test
    void negativeBaseFeeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new DeliveryFeeCalculator(-1, 2));
    }

    @Test
    void negativeFeePerUnitIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new DeliveryFeeCalculator(5, -0.5));
    }

    @Test
    void negativeDistanceIsRejected() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator(5, 2);
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(-1));
    }
}