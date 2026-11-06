package com.fooddelivery.service;

import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.User;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.RestaurantRepository;
import java.util.List;

public class OrderService {
    private OrderRepository orderRepository;
    private RestaurantRepository restaurantRepository;
    private int counter = 1;

    public OrderService(OrderRepository orderRepository, RestaurantRepository restaurantRepository) {
        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public Order placeOrder(User customer, String restaurantId, List<OrderItem> items,
                            String address, Location location) {
        if (customer == null) {
            throw new InvalidOrderException("Customer is required");
        }

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new InvalidOrderException("Restaurant not found"));

        if (!restaurant.isOpen()) {
            throw new InvalidOrderException("Restaurant is closed");
        }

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

        if (address == null || address.trim().isEmpty() || location == null) {
            throw new InvalidOrderException("Invalid delivery address");
        }

        if (!restaurant.isWithinDeliveryZone(location)) {
            throw new InvalidOrderException("Address is outside the delivery zone");
        }

        Order order = new Order("ORD-" + counter, customer, restaurant, items, address, location);

        if (order.getTotal() < restaurant.getMinimumOrderValue()) {
            throw new InvalidOrderException("Order is below the minimum value");
        }

        counter++;
        orderRepository.save(order);
        return order;
    }

    public Order cancelOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new InvalidOrderException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOrderException("Only pending orders can be cancelled");
        }

        order.setStatus(OrderStatus.CANCELLED);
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

        order.setStatus(newStatus);
        return order;
    }
}