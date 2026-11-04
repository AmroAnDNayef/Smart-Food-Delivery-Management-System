package com.fooddelivery.notification;

import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;

/** Observer that turns a status change into a notification message. */
public class NotificationObserver implements OrderStatusObserver {
    private final NotificationService notificationService;

    public NotificationObserver(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void onStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        notificationService.send("Order status changed from " + oldStatus + " to " + newStatus);
    }
}