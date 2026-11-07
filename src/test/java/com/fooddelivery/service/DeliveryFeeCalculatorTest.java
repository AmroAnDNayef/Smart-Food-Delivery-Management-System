package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DeliveryFeeCalculatorTest {
    private static final double DELTA = 0.001;

    @Test
    void zeroDistanceCostsOnlyTheBaseFee() {
        assertEquals(2.0, new DeliveryFeeCalculator(2.0, 1.5).calculate(0), DELTA);
    }

    @Test
    void feeIsBasedOnDeliveryDistance() {
        // 2.0 + 10 * 1.5 = 17.0
        assertEquals(17.0, new DeliveryFeeCalculator(2.0, 1.5).calculate(10), DELTA);
    }

    @Test
    void longerDistanceCostsMore() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator(2.0, 1.5);
        double near = calculator.calculate(3);
        double far = calculator.calculate(8);
        assertEquals(true, far > near);
    }

    @Test
    void zeroFeesAreAllowed() {
        assertEquals(0.0, new DeliveryFeeCalculator(0, 0).calculate(5), DELTA);
    }

    @Test
    void negativeBaseFeeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new DeliveryFeeCalculator(-1, 1));
    }

    @Test
    void negativeFeePerUnitIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new DeliveryFeeCalculator(1, -1));
    }

    @Test
    void negativeDistanceIsRejected() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator(2.0, 1.5);
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(-1));
    }
}