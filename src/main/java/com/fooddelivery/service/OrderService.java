package com.fooddelivery.service;

import com.fooddelivery.domain.ExpressOrder;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.domain.OrderType;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.ScheduledOrder;
import com.fooddelivery.domain.StandardOrder;
import com.fooddelivery.domain.User;
import com.fooddelivery.notification.OrderStatusPublisher;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.RestaurantRepository;
import java.time.LocalDateTime;
import java.util.List;

public class OrderService {
    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final TimeProvider timeProvider;
    private final OrderStatusPublisher publisher;
    private int counter = 1;

    public OrderService(OrderRepository orderRepository, RestaurantRepository restaurantRepository) {
        this(orderRepository, restaurantRepository, new SystemTimeProvider());
    }

    public OrderService(OrderRepository orderRepository, RestaurantRepository restaurantRepository,
                        TimeProvider timeProvider) {
        this(orderRepository, restaurantRepository, timeProvider, new OrderStatusPublisher());
    }

    public OrderService(OrderRepository orderRepository, RestaurantRepository restaurantRepository,
                        TimeProvider timeProvider, OrderStatusPublisher publisher) {
        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
        this.timeProvider = timeProvider;
        this.publisher = publisher;
    }

    public Order placeOrder(User customer, String restaurantId, List<OrderItem> items,
                            String address, Location location) {
        return placeOrder(customer, restaurantId, items, address, location, OrderType.STANDARD, null);
    }

    public Order placeOrder(User customer, String restaurantId, List<OrderItem> items,
                            String address, Location location, OrderType type,
                            LocalDateTime scheduledTime) {
        if (customer == null) {
            throw new InvalidOrderException("Customer is required");
        }
        if (type == null) {
            throw new InvalidOrderException("Order type is required");
        }

        Restaurant restaurant = findOpenRestaurant(restaurantId);
        validateItems(items);
        validateAddress(restaurant, address, location);

        Order order = createOrder(type, "ORD-" + counter, customer, restaurant, items,
                address, location, scheduledTime);

        if (!order.isValidAt(timeProvider.now())) {
            throw new InvalidOrderException("Scheduled time must be in the future");
        }

        if (order.getTotal() < restaurant.getMinimumOrderValue()) {
            throw new InvalidOrderException("Order is below the minimum value");
        }

        counter++;
        orderRepository.save(order);
        return order;
    }

    private Restaurant findOpenRestaurant(String restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new InvalidOrderException("Restaurant not found"));
        if (!restaurant.isOpen()) {
            throw new InvalidOrderException("Restaurant is closed");
        }
        return restaurant;
    }

    private void validateItems(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new InvalidOrderException("Order is empty");
        }
        for (OrderItem item : items) {
            if (item.getQuantity() <= 0) {
                throw new InvalidOrderException("Invalid quantity");
            }
            if (!item.getMenuItem().isAvailable()) {
                throw new InvalidOrderException("Item is not available");
            }
        }
    }

    private void validateAddress(Restaurant restaurant, String address, Location location) {
        if (address == null || address.trim().isEmpty() || location == null) {
            throw new InvalidOrderException("Invalid delivery address");
        }
        if (!restaurant.isWithinDeliveryZone(location)) {
            throw new InvalidOrderException("Address is outside the delivery zone");
        }
    }

    private Order createOrder(OrderType type, String id, User customer, Restaurant restaurant,
                              List<OrderItem> items, String address, Location location,
                              LocalDateTime scheduledTime) {
        switch (type) {
            case STANDARD:
                return new StandardOrder(id, customer, restaurant, items, address, location);
            case EXPRESS:
                return new ExpressOrder(id, customer, restaurant, items, address, location);
            case SCHEDULED:
                if (scheduledTime == null) {
                    throw new InvalidOrderException("Scheduled time is required");
                }
                return new ScheduledOrder(id, customer, restaurant, items, address, location,
                        scheduledTime);
            default:
                throw new InvalidOrderException("Unknown order type");
        }
    }

    public Order cancelOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new InvalidOrderException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOrderException("Only pending orders can be cancelled");
        }

        publisher.changeStatus(order, OrderStatus.CANCELLED);
        return order;
    }

    public Order updateStatus(String orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new InvalidOrderException("Order not found"));

        if (newStatus == null) {
            throw new InvalidOrderException("Status is required");
        }

        if (!order.getStatus().canMoveTo(newStatus)) {
            throw new InvalidOrderException("Cannot change status from "
                    + order.getStatus() + " to " + newStatus);
        }

        publisher.changeStatus(order, newStatus);
        return order;
    }
}
