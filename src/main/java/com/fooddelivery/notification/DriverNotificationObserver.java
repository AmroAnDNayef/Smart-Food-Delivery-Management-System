package com.fooddelivery.notification;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;

/**
 * Observer that notifies the driver assigned to an order when the order is
 * ready for pickup or when it is cancelled. Orders without an assigned driver
 * produce no notification.
 */
public class DriverNotificationObserver implements OrderStatusObserver {

    private final NotificationService notificationService;

    /**
     * Creates an observer that sends its messages through the given service.
     *
     * @param notificationService the service used to notify the driver
     */
    public DriverNotificationObserver(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Notifies the assigned driver if the new status is relevant to them.
     * Nothing is sent when no driver is assigned or the status is not relevant.
     *
     * @param order     the order whose status changed
     * @param oldStatus the previous status
     * @param newStatus the new status
     */
    @Override
    public void onStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        Driver driver = order.getDriver();
        if (driver == null) {
            return;
        }
        if (newStatus == OrderStatus.READY) {
            notificationService.send("Driver " + driver.getName() + ": order "
                    + order.getId() + " is ready for pickup");
        } else if (newStatus == OrderStatus.CANCELLED) {
            notificationService.send("Driver " + driver.getName() + ": order "
                    + order.getId() + " was cancelled");
        }
    }
}