package com.fooddelivery.service;

/**
 * Abstraction of a payment method. Each supported method (for example cash)
 * implements this interface, which also lets tests replace it with a mock.
 */
public interface PaymentProcessor {

    /**
     * Tries to process a payment of the given amount.
     *
     * @param amount the amount paid by the customer
     * @return {@code true} if the payment was accepted, {@code false} otherwise
     */
    boolean process(double amount);
}