package com.fooddelivery.notification;

import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;

/**
 * Observer that notifies the restaurant about the order status changes it cares
 * about: when an order is confirmed (time to start preparing), when it is
 * cancelled and when the driver picks it up.
 */
public class RestaurantNotificationObserver implements OrderStatusObserver {

    private final NotificationService notificationService;

    /**
     * Creates an observer that sends its messages through the given service.
     *
     * @param notificationService the service used to notify the restaurant
     */
    public RestaurantNotificationObserver(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Notifies the restaurant if the new status is relevant to it. Other
     * statuses are ignored.
     *
     * @param order     the order whose status changed
     * @param oldStatus the previous status
     * @param newStatus the new status
     */
    @Override
    public void onStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        if (newStatus == OrderStatus.CONFIRMED) {
            notificationService.send("Order " + order.getId() + " is confirmed, start preparing it");
        } else if (newStatus == OrderStatus.CANCELLED) {
            notificationService.send("Order " + order.getId() + " was cancelled");
        } else if (newStatus == OrderStatus.OUT_FOR_DELIVERY) {
            notificationService.send("Order " + order.getId() + " was picked up by the driver");
        }
    }
}