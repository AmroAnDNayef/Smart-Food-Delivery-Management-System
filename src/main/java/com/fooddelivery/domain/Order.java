package com.fooddelivery.domain;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
public class Order {
    private Driver driver;
    private final String id;
    private final User customer;
    private final Restaurant restaurant;
    private final List<OrderItem> items;
    private final String deliveryAddress;
    private final Location deliveryLocation;
    private OrderStatus status;
    private double deliveryFee;
    private double finalPrice;
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    public Order(String id, User customer, Restaurant restaurant, List<OrderItem> items,
                 String deliveryAddress, Location deliveryLocation) {
        this.id = id;
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = new ArrayList<>(items);
        this.deliveryAddress = deliveryAddress;
        this.deliveryLocation = deliveryLocation;
        this.status = OrderStatus.PENDING;
        this.finalPrice = getTotal();
    }

    public String getId() {
        return id;
    }

    public User getCustomer() {
        return customer;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public Location getDeliveryLocation() {
        return deliveryLocation;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public double getTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }
    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }
    public double getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public double getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(double finalPrice) {
        this.finalPrice = finalPrice;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    public OrderType getType() {
        return OrderType.STANDARD;
    }

    public double getExtraDeliveryFee() {
        return 0;
    }

    public boolean isValidAt(LocalDateTime now) {
        return true;
    }

    public int getTotalQuantity() {
        int total = 0;
        for (OrderItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }
}
