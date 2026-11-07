package com.fooddelivery.domain;
import java.time.LocalDateTime;
import java.util.List;

public class ScheduledOrder extends Order {
    private final LocalDateTime scheduledTime;

    public ScheduledOrder(String id, User customer, Restaurant restaurant, List<OrderItem> items,
                          String deliveryAddress, Location deliveryLocation,
                          LocalDateTime scheduledTime) {
        super(id, customer, restaurant, items, deliveryAddress, deliveryLocation);
        if (scheduledTime == null) {
            throw new IllegalArgumentException("Scheduled time is required");
        }
        this.scheduledTime = scheduledTime;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    @Override
    public OrderType getType() {
        return OrderType.SCHEDULED;
    }

    @Override
    public boolean isValidAt(LocalDateTime now) {
        return scheduledTime.isAfter(now);
    }
}