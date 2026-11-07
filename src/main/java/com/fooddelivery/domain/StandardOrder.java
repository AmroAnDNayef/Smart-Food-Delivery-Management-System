package com.fooddelivery.domain;

import java.util.List;

public class StandardOrder extends Order {
    public StandardOrder(String id, User customer, Restaurant restaurant, List<OrderItem> items,
                         String deliveryAddress, Location deliveryLocation) {
        super(id, customer, restaurant, items, deliveryAddress, deliveryLocation);
    }

    @Override
    public OrderType getType() {
        return OrderType.STANDARD;
    }
}