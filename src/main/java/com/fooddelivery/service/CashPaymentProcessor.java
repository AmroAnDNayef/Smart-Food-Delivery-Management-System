package com.fooddelivery.service;

/**
 * Payment processor for cash payments. A cash payment is valid when the
 * amount handed over is a finite number greater than zero.
 */
public class CashPaymentProcessor implements PaymentProcessor {

    /**
     * Accepts the payment if the amount is a positive, finite number.
     *
     * @param amount the cash amount handed over
     * @return {@code true} if the amount is valid, {@code false} otherwise
     */
    @Override
    public boolean process(double amount) {
        return Double.isFinite(amount) && amount > 0;
    }
}