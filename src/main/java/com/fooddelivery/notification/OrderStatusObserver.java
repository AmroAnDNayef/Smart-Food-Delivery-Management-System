package com.fooddelivery.notification;

import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;

public interface OrderStatusObserver {
    void onStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus);
}