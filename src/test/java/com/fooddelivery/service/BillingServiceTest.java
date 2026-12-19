package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fooddelivery.domain.ExpressOrder;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.PaymentStatus;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.Role;
import com.fooddelivery.domain.User;
import com.fooddelivery.strategy.NormalPricing;
import com.fooddelivery.strategy.PeakHourPricing;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BillingServiceTest {
    private PaymentService paymentService;
    private BillingService service;
    private User customer;
    private Restaurant restaurant;
    private List<OrderItem> items;
    private Order order;

    @BeforeEach
    void setUp() {
        paymentService = mock(PaymentService.class);
        service = new BillingService(new DeliveryFeeCalculator(2.0, 1.0), paymentService);

        customer = new User("sara", "1234", Role.CUSTOMER);
        restaurant = new Restaurant("r1", "Pizza Place", true);
        items = new ArrayList<>();
        items.add(new OrderItem(new MenuItem("Pizza", 20.0, true), 1));
        order = new Order("ORD-1", customer, restaurant, items, "Street 1", new Location(3, 4));
    }

    @Test
    void deliveryFeeDependsOnDistance() {
        service.calculateBill(order, new NormalPricing());

        assertEquals(7.0, order.getDeliveryFee(), 0.001);
    }

    @Test
    void finalPriceIncludesDeliveryFee() {
        double price = service.calculateBill(order, new NormalPricing());

        assertEquals(27.0, price, 0.001);
        assertEquals(27.0, order.getFinalPrice(), 0.001);
    }

    @Test
    void pricingStrategyIsApplied() {
        double price = service.calculateBill(order, new PeakHourPricing());

        assertEquals(30.5, price, 0.001);
    }

    @Test
    void expressOrderAddsExtraFee() {
        Order express = new ExpressOrder("ORD-2", customer, restaurant, items,
                "Street 1", new Location(3, 4));

        service.calculateBill(express, new NormalPricing());

        assertEquals(12.0, express.getDeliveryFee(), 0.001);
        assertEquals(32.0, express.getFinalPrice(), 0.001);
    }

    @Test
    void nullOrderIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculateBill(null, new NormalPricing()));
    }

    @Test
    void nullStrategyIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculateBill(order, null));
    }

    @Test
    void checkoutSendsPaymentToPaymentService() {
        when(paymentService.pay(order, 50.0)).thenReturn(PaymentStatus.PAID);

        boolean result = service.checkout(order, new NormalPricing(), 50.0);

        assertTrue(result);
        verify(paymentService).pay(order, 50.0);
    }

    @Test
    void checkoutReturnsFalseWhenPaymentIsRejected() {
        when(paymentService.pay(order, 5.0)).thenReturn(PaymentStatus.FAILED);

        boolean result = service.checkout(order, new NormalPricing(), 5.0);

        assertFalse(result);
    }
}