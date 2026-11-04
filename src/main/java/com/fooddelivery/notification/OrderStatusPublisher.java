package com.fooddelivery.notification;

import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;
import java.util.ArrayList;
import java.util.List;

/** Changes order statuses and notifies all registered observers. */
public class OrderStatusPublisher {
    private final List<OrderStatusObserver> observers = new ArrayList<>();

    public void addObserver(OrderStatusObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(OrderStatusObserver observer) {
        observers.remove(observer);
    }

    /** Sets the new status and notifies observers. Does nothing if the status is unchanged. */
    public void changeStatus(Order order, OrderStatus newStatus) {
        OrderStatus oldStatus = order.getStatus();
        if (oldStatus == newStatus) {
            return;
        }
        order.setStatus(newStatus);
        for (OrderStatusObserver observer : observers) {
            observer.onStatusChanged(order, oldStatus, newStatus);
        }
    }
}