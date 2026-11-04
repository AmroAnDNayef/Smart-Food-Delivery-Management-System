package com.fooddelivery.notification;

import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;

/** Observer that is told when an order's status changes. */
public interface OrderStatusObserver {
    void onStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus);
}