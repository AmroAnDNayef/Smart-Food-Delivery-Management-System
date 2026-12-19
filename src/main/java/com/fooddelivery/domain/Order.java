package com.fooddelivery.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A customer's order from one restaurant.
 *
 * <p>An order holds the ordered items, the delivery address, its current
 * {@link OrderStatus}, the assigned {@link Driver}, and the billing details
 * (delivery fee, final price and payment status). This class represents a
 * standard order. {@link ExpressOrder} and {@link ScheduledOrder} extend it
 * and override the type-specific rules.</p>
 */
public class Order {
    /** The driver assigned to deliver this order, or {@code null} if none yet. */
    private Driver driver;

    /** Unique id of the order, for example {@code ORD-1}. */
    private final String id;

    /** The customer who placed the order. */
    private final User customer;

    /** The restaurant the order was placed with. */
    private final Restaurant restaurant;

    /** The ordered items, each with its quantity. */
    private final List<OrderItem> items;

    /** The delivery address entered by the customer. */
    private final String deliveryAddress;

    /** The map location of the delivery address. */
    private final Location deliveryLocation;

    /** The current status of the order in its lifecycle. */
    private OrderStatus status;

    /** The delivery fee calculated for this order. */
    private double deliveryFee;

    /** The final bill: items total plus delivery fee, after pricing rules. */
    private double finalPrice;

    /** Whether the order has been paid. New orders are {@code UNPAID}. */
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    /**
     * Creates a new order with status {@code PENDING} and no driver.
     * The final price starts as the items total, without a delivery fee.
     *
     * @param id               the unique id of the order
     * @param customer         the customer who placed the order
     * @param restaurant       the restaurant the order is placed with
     * @param items            the ordered items; the list is copied
     * @param deliveryAddress  the delivery address
     * @param deliveryLocation the map location of the delivery address
     */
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

    /**
     * Returns the id of the order.
     *
     * @return the unique order id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the customer who placed the order.
     *
     * @return the customer
     */
    public User getCustomer() {
        return customer;
    }

    /**
     * Returns the restaurant the order was placed with.
     *
     * @return the restaurant
     */
    public Restaurant getRestaurant() {
        return restaurant;
    }

    /**
     * Returns a copy of the ordered items, so callers cannot change the order.
     *
     * @return a new list of the order items
     */
    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Returns the delivery address.
     *
     * @return the delivery address text
     */
    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    /**
     * Returns the map location of the delivery address.
     *
     * @return the delivery location
     */
    public Location getDeliveryLocation() {
        return deliveryLocation;
    }

    /**
     * Returns the current status of the order.
     *
     * @return the order status
     */
    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Sets the status of the order. This method does not check whether the
     * transition is allowed; use {@code OrderService.updateStatus} for that.
     *
     * @param status the new status
     */
    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    /**
     * Calculates the total price of all items, without the delivery fee.
     *
     * @return the sum of price times quantity for every item
     */
    public double getTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /**
     * Returns the driver assigned to this order.
     *
     * @return the assigned driver, or {@code null} if no driver is assigned yet
     */
    public Driver getDriver() {
        return driver;
    }

    /**
     * Records the driver assigned to this order.
     *
     * @param driver the driver who will deliver the order
     */
    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    /**
     * Returns the delivery fee of the order.
     *
     * @return the delivery fee
     */
    public double getDeliveryFee() {
        return deliveryFee;
    }

    /**
     * Sets the delivery fee of the order.
     *
     * @param deliveryFee the delivery fee
     */
    public void setDeliveryFee(double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    /**
     * Returns the final price of the order, including the delivery fee.
     *
     * @return the final price
     */
    public double getFinalPrice() {
        return finalPrice;
    }

    /**
     * Sets the final price of the order.
     *
     * @param finalPrice the final price after the pricing strategy is applied
     */
    public void setFinalPrice(double finalPrice) {
        this.finalPrice = finalPrice;
    }

    /**
     * Returns the payment status of the order.
     *
     * @return the payment status
     */
    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    /**
     * Sets the payment status of the order.
     *
     * @param paymentStatus the new payment status
     */
    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    /**
     * Returns the type of this order. Subclasses override this method.
     *
     * @return {@code STANDARD} for a plain order
     */
    public OrderType getType() {
        return OrderType.STANDARD;
    }

    /**
     * Returns the extra delivery fee that this order type adds. Subclasses
     * such as {@link ExpressOrder} override this method.
     *
     * @return {@code 0} for a standard order
     */
    public double getExtraDeliveryFee() {
        return 0;
    }

    /**
     * Checks whether the order is valid at the given time. Subclasses such as
     * {@link ScheduledOrder} override this method to require a future time.
     *
     * @param now the current date and time
     * @return {@code true} for a standard order, which is always valid
     */
    public boolean isValidAt(LocalDateTime now) {
        return true;
    }

    /**
     * Counts the total number of units in the order. Drivers use this to check
     * whether they can carry the order.
     *
     * @return the sum of the quantities of all items
     */
    public int getTotalQuantity() {
        int total = 0;
        for (OrderItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    /**
     * Calculates the distance from the restaurant to the delivery location.
     * Drivers and the billing service use it to check limits and fees.
     *
     * @return the delivery distance
     */
    public double getDeliveryDistance() {
        return restaurant.getLocation().distanceTo(deliveryLocation);
    }
}
