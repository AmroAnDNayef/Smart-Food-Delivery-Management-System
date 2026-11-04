package com.fooddelivery.notification;

import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;

/** Tells the customer when their order is out for delivery or delivered. */
public class CustomerNotificationObserver implements OrderStatusObserver {
    private final NotificationService notificationService;

    public CustomerNotificationObserver(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void onStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        if (newStatus == OrderStatus.OUT_FOR_DELIVERY) {
            notificationService.send("Your order is out for delivery");
        } else if (newStatus == OrderStatus.DELIVERED) {
            notificationService.send("Your order has been delivered");
        }
    }
}