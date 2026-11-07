package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.Role;
import com.fooddelivery.domain.User;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.RestaurantRepository;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderServiceTest {
    private OrderRepository orderRepository;
    private RestaurantRepository restaurantRepository;
    private Restaurant restaurant;
    private OrderService service;

    private User customer;
    private Location location;
    private List<OrderItem> items;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        restaurantRepository = mock(RestaurantRepository.class);
        restaurant = mock(Restaurant.class);

        when(restaurantRepository.findById("1")).thenReturn(Optional.of(restaurant));
        when(restaurant.isOpen()).thenReturn(true);
        when(restaurant.isWithinDeliveryZone(any())).thenReturn(true);

        service = new OrderService(orderRepository, restaurantRepository);

        customer = new User("sara", "1234", Role.CUSTOMER);
        location = new Location(1, 1);
        MenuItem pizza = new MenuItem("Margherita", 12.5, true);
        MenuItem cola = new MenuItem("Cola", 3.0, true);
        items = Arrays.asList(new OrderItem(pizza, 2), new OrderItem(cola, 1));
    }

    private Order place() {
        return service.placeOrder(customer, "1", items, "Main Street 5", location);
    }

    private void assertRejected(String expectedMessage, Runnable action) {
        InvalidOrderException ex = assertThrows(InvalidOrderException.class, action::run);
        assertEquals(expectedMessage, ex.getMessage());
    }

    // ---------- US2.1: place a food order ----------

    @Test
    void orderRecordIsCreatedAndSaved() {
        Order order = place();

        assertEquals("ORD-1", order.getId());
        verify(orderRepository).save(order);
    }

    @Test
    void newOrderStatusIsPending() {
        assertEquals(OrderStatus.PENDING, place().getStatus());
    }

    @Test
    void correctOrderTotalIsCalculated() {
        // 2 x 12.5 + 1 x 3.0 = 28.0
        assertEquals(28.0, place().getTotal(), 0.001);
    }

    @Test
    void orderIdsIncreaseForEachOrder() {
        place();
        assertEquals("ORD-2", place().getId());
    }

    // ---------- US2.2: prevent invalid orders ----------

    @Test
    void orderWithUnavailableItemIsRejected() {
        MenuItem soldOut = new MenuItem("Truffle Pizza", 25.0, false);
        items = Collections.singletonList(new OrderItem(soldOut, 1));

        assertRejected("Item is not available", this::place);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void emptyOrderIsRejected() {
        items = Collections.emptyList();

        assertRejected("Order is empty", this::place);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void nullItemListIsRejected() {
        items = null;

        assertRejected("Order is empty", this::place);
    }

    @Test
    void zeroQuantityIsRejected() {
        items = Collections.singletonList(
                new OrderItem(new MenuItem("Cola", 3.0, true), 0));

        assertRejected("Invalid quantity", this::place);
    }

    @Test
    void negativeQuantityIsRejected() {
        items = Collections.singletonList(
                new OrderItem(new MenuItem("Cola", 3.0, true), -2));

        assertRejected("Invalid quantity", this::place);
    }

    @Test
    void missingCustomerIsRejected() {
        assertRejected("Customer is required",
                () -> service.placeOrder(null, "1", items, "Main Street 5", location));
    }

    @Test
    void unknownRestaurantIsRejected() {
        when(restaurantRepository.findById("99")).thenReturn(Optional.empty());

        assertRejected("Restaurant not found",
                () -> service.placeOrder(customer, "99", items, "Main Street 5", location));
    }

    @Test
    void closedRestaurantIsRejected() {
        when(restaurant.isOpen()).thenReturn(false);

        assertRejected("Restaurant is closed", this::place);
    }

    // ---------- US2.3: enforce delivery policies ----------

    @Test
    void addressOutsideDeliveryZoneIsRejected() {
        when(restaurant.isWithinDeliveryZone(any())).thenReturn(false);

        assertRejected("Address is outside the delivery zone", this::place);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void orderBelowMinimumValueIsRejected() {
        when(restaurant.getMinimumOrderValue()).thenReturn(50.0);

        assertRejected("Order is below the minimum value", this::place);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void orderExactlyAtMinimumValueIsAccepted() {
        when(restaurant.getMinimumOrderValue()).thenReturn(28.0);

        assertEquals(OrderStatus.PENDING, place().getStatus());
    }

    @Test
    void nullAddressIsRejected() {
        assertRejected("Invalid delivery address",
                () -> service.placeOrder(customer, "1", items, null, location));
    }

    @Test
    void blankAddressIsRejected() {
        assertRejected("Invalid delivery address",
                () -> service.placeOrder(customer, "1", items, "   ", location));
    }

    @Test
    void missingLocationIsRejected() {
        assertRejected("Invalid delivery address",
                () -> service.placeOrder(customer, "1", items, "Main Street 5", null));
    }

    // ---------- US2.4: cancel an order ----------

    @Test
    void pendingOrderCanBeCancelled() {
        Order order = place();
        when(orderRepository.findById("ORD-1")).thenReturn(Optional.of(order));

        Order cancelled = service.cancelOrder("ORD-1");

        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    void orderOutForDeliveryCannotBeCancelled() {
        Order order = place();
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        when(orderRepository.findById("ORD-1")).thenReturn(Optional.of(order));

        assertRejected("Only pending orders can be cancelled",
                () -> service.cancelOrder("ORD-1"));
        assertEquals(OrderStatus.OUT_FOR_DELIVERY, order.getStatus());
    }

    @Test
    void deliveredOrderCannotBeCancelled() {
        Order order = place();
        order.setStatus(OrderStatus.DELIVERED);
        when(orderRepository.findById("ORD-1")).thenReturn(Optional.of(order));

        assertRejected("Only pending orders can be cancelled",
                () -> service.cancelOrder("ORD-1"));
    }

    @Test
    void alreadyCancelledOrderCannotBeCancelledAgain() {
        Order order = place();
        order.setStatus(OrderStatus.CANCELLED);
        when(orderRepository.findById("ORD-1")).thenReturn(Optional.of(order));

        assertRejected("Only pending orders can be cancelled",
                () -> service.cancelOrder("ORD-1"));
    }

    @Test
    void cancellingUnknownOrderIsRejected() {
        when(orderRepository.findById("ORD-99")).thenReturn(Optional.empty());

        assertRejected("Order not found", () -> service.cancelOrder("ORD-99"));
    }
}