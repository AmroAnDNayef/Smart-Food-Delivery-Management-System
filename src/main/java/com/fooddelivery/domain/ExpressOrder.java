package com.fooddelivery.domain;

import java.util.List;

public class ExpressOrder extends Order {
    public static final double EXPRESS_FEE = 5.0;

    public ExpressOrder(String id, User customer, Restaurant restaurant, List<OrderItem> items,
                        String deliveryAddress, Location deliveryLocation) {
        super(id, customer, restaurant, items, deliveryAddress, deliveryLocation);
    }

    @Override
    public OrderType getType() {
        return OrderType.EXPRESS;
    }

    @Override
    public double getExtraDeliveryFee() {
        return EXPRESS_FEE;
    }
}