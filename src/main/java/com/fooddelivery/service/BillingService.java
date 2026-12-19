package com.fooddelivery.service;

import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.PaymentStatus;
import com.fooddelivery.strategy.PricingStrategy;

public class BillingService {
    private final DeliveryFeeCalculator feeCalculator;
    private final PaymentService paymentService;

    public BillingService(DeliveryFeeCalculator feeCalculator, PaymentService paymentService) {
        this.feeCalculator = feeCalculator;
        this.paymentService = paymentService;
    }

    public double calculateBill(Order order, PricingStrategy strategy) {
        if (order == null || strategy == null) {
            throw new IllegalArgumentException("Order and pricing strategy are required");
        }

        double fee = feeCalculator.calculate(order.getDeliveryDistance()) + order.getExtraDeliveryFee();
        double finalPrice = strategy.calculateFinalPrice(order.getTotal(), fee);

        order.setDeliveryFee(fee);
        order.setFinalPrice(finalPrice);
        return finalPrice;
    }

    public boolean checkout(Order order, PricingStrategy strategy, double amount) {
        calculateBill(order, strategy);
        return paymentService.pay(order, amount) == PaymentStatus.PAID;
    }
}
