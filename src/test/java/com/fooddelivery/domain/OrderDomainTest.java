package com.fooddelivery.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderDomainTest {
    private static final double DELTA = 0.001;

    private User customer;
    private Restaurant restaurant;
    private Location location;
    private List<OrderItem> items;

    @BeforeEach
    void setUp() {
        customer = new User("sara", "1234", Role.CUSTOMER);
        restaurant = new Restaurant("1", "Pizza Place", true);
        location = new Location(1, 1);
        items = new ArrayList<>();
        items.add(new OrderItem(new MenuItem("Margherita", 12.5, true), 2));
        items.add(new OrderItem(new MenuItem("Cola", 3.0, true), 1));
    }

    private Order standardOrder() {
        return new StandardOrder("ORD-1", customer, restaurant, items, "Main Street 5", location);
    }

    // ---------- Order basics ----------

    @Test
    void newOrderStartsAsPendingAndUnpaid() {
        Order order = standardOrder();

        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(PaymentStatus.UNPAID, order.getPaymentStatus());
        assertNull(order.getDriver());
    }

    @Test
    void orderKeepsItsDetails() {
        Order order = standardOrder();

        assertEquals("ORD-1", order.getId());
        assertEquals(customer, order.getCustomer());
        assertEquals(restaurant, order.getRestaurant());
        assertEquals("Main Street 5", order.getDeliveryAddress());
        assertEquals(location, order.getDeliveryLocation());
    }

    @Test
    void totalAndQuantityAreCalculatedFromItems() {
        Order order = standardOrder();

        assertEquals(28.0, order.getTotal(), DELTA);
        assertEquals(3, order.getTotalQuantity());
    }

    @Test
    void finalPriceStartsAsTheItemsTotal() {
        Order order = standardOrder();

        assertEquals(28.0, order.getFinalPrice(), DELTA);
        assertEquals(0.0, order.getDeliveryFee(), DELTA);
    }

    @Test
    void deliveryFeeAndFinalPriceCanBeSet() {
        Order order = standardOrder();
        order.setDeliveryFee(4.0);
        order.setFinalPrice(32.0);

        assertEquals(4.0, order.getDeliveryFee(), DELTA);
        assertEquals(32.0, order.getFinalPrice(), DELTA);
    }

    @Test
    void paymentStatusCanBeUpdated() {
        Order order = standardOrder();
        order.setPaymentStatus(PaymentStatus.PAID);

        assertEquals(PaymentStatus.PAID, order.getPaymentStatus());
    }

    @Test
    void driverCanBeAssigned() {
        Order order = standardOrder();
        Driver driver = new MotorcycleDriver("m1", "Omar", new Location(0, 0));
        order.setDriver(driver);

        assertEquals(driver, order.getDriver());
    }

    @Test
    void orderKeepsItsOwnCopyOfTheItems() {
        Order order = standardOrder();
        items.add(new OrderItem(new MenuItem("Fries", 4.0, true), 5));
        order.getItems().clear();

        assertEquals(2, order.getItems().size());
        assertEquals(3, order.getTotalQuantity());
    }

    // ---------- Order types ----------

    @Test
    void standardOrderFollowsNormalDeliveryPolicies() {
        Order order = standardOrder();

        assertEquals(OrderType.STANDARD, order.getType());
        assertEquals(0.0, order.getExtraDeliveryFee(), DELTA);
        assertTrue(order.isValidAt(LocalDateTime.of(2026, 11, 10, 12, 0)));
    }

    @Test
    void expressOrderHasAnAdditionalDeliveryFee() {
        Order order = new ExpressOrder("ORD-2", customer, restaurant, items,
                "Main Street 5", location);

        assertEquals(OrderType.EXPRESS, order.getType());
        assertEquals(ExpressOrder.EXPRESS_FEE, order.getExtraDeliveryFee(), DELTA);
        assertTrue(order.getExtraDeliveryFee() > 0);
    }

    @Test
    void scheduledOrderIsOnlyValidBeforeItsScheduledTime() {
        LocalDateTime scheduled = LocalDateTime.of(2026, 11, 10, 18, 0);
        ScheduledOrder order = new ScheduledOrder("ORD-3", customer, restaurant, items,
                "Main Street 5", location, scheduled);

        assertEquals(OrderType.SCHEDULED, order.getType());
        assertEquals(scheduled, order.getScheduledTime());
        assertTrue(order.isValidAt(scheduled.minusMinutes(1)));
        assertFalse(order.isValidAt(scheduled));
        assertFalse(order.isValidAt(scheduled.plusMinutes(1)));
    }

    @Test
    void scheduledOrderRequiresATime() {
        assertThrows(IllegalArgumentException.class, () -> new ScheduledOrder("ORD-3", customer,
                restaurant, items, "Main Street 5", location, null));
    }

    @Test
    void orderTypeHasThreeValues() {
        assertEquals(3, OrderType.values().length);
        assertEquals(OrderType.EXPRESS, OrderType.valueOf("EXPRESS"));
    }
}