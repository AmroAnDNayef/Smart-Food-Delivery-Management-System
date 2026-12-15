package com.fooddelivery.service;

import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.domain.PaymentStatus;
import com.fooddelivery.notification.NotificationService;

/**
 * Handles the payment of orders. The payment itself is delegated to a
 * {@link PaymentProcessor} (cash by default), and the result is recorded on the
 * order as its {@link PaymentStatus}.
 */
public class PaymentService {

    private final PaymentProcessor processor;
    private final NotificationService notificationService;

    /**
     * Creates a service that accepts cash payments and sends no notifications.
     */
    public PaymentService() {
        this(new CashPaymentProcessor(), message -> { });
    }

    /**
     * Creates a service that accepts cash payments.
     *
     * @param notificationService the service used to notify the customer
     */
    public PaymentService(NotificationService notificationService) {
        this(new CashPaymentProcessor(), notificationService);
    }

    /**
     * Creates a service with a specific payment processor.
     *
     * @param processor           the processor that handles the payment
     * @param notificationService the service used to notify the customer
     */
    public PaymentService(PaymentProcessor processor, NotificationService notificationService) {
        this.processor = processor;
        this.notificationService = notificationService;
    }

    /**
     * Pays an order. The payment is valid when the amount covers the order's
     * final price and the processor accepts it. The result is recorded on the
     * order: {@link PaymentStatus#PAID} on success, {@link PaymentStatus#FAILED}
     * when the payment is rejected. A failed order can be paid again.
     *
     * @param order  the order to pay
     * @param amount the amount paid by the customer
     * @return the payment status recorded on the order
     * @throws InvalidOrderException if the order is missing, cancelled or already paid
     */
    public PaymentStatus pay(Order order, double amount) {
        if (order == null) {
            throw new InvalidOrderException("Order is required");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderException("Cancelled orders cannot be paid");
        }
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new InvalidOrderException("Order is already paid");
        }

        boolean covered = amount >= order.getFinalPrice();
        if (covered && processor.process(amount)) {
            order.setPaymentStatus(PaymentStatus.PAID);
            notificationService.send("Payment received for order " + order.getId());
        } else {
            order.setPaymentStatus(PaymentStatus.FAILED);
        }
        return order.getPaymentStatus();
    }
}