package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fooddelivery.domain.ExpressOrder;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.OrderType;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.Role;
import com.fooddelivery.domain.User;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.RestaurantRepository;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderTypeServiceTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 10, 12, 0);

    private OrderRepository orderRepository;
    private TimeProvider timeProvider;
    private OrderService service;

    private User customer;
    private Location location;
    private List<OrderItem> items;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        RestaurantRepository restaurantRepository = mock(RestaurantRepository.class);
        Restaurant restaurant = mock(Restaurant.class);
        timeProvider = mock(TimeProvider.class);

        when(restaurantRepository.findById("1")).thenReturn(Optional.of(restaurant));
        when(restaurant.isOpen()).thenReturn(true);
        when(restaurant.isWithinDeliveryZone(any())).thenReturn(true);
        when(timeProvider.now()).thenReturn(NOW);

        service = new OrderService(orderRepository, restaurantRepository, timeProvider);

        customer = new User("sara", "1234", Role.CUSTOMER);
        location = new Location(1, 1);
        items = Collections.singletonList(
                new OrderItem(new MenuItem("Margherita", 12.5, true), 2));
    }

    private Order place(OrderType type, LocalDateTime scheduledTime) {
        return service.placeOrder(customer, "1", items, "Main Street 5", location,
                type, scheduledTime);
    }

    // ---------- US5.1: multiple order types ----------

    @Test
    void standardOrderIsCreated() {
        Order order = place(OrderType.STANDARD, null);

        assertEquals(OrderType.STANDARD, order.getType());
        verify(orderRepository).save(order);
    }

    @Test
    void expressOrderIsCreated() {
        Order order = place(OrderType.EXPRESS, null);

        assertEquals(OrderType.EXPRESS, order.getType());
        verify(orderRepository).save(order);
    }

    @Test
    void scheduledOrderForTheFutureIsCreated() {
        Order order = place(OrderType.SCHEDULED, NOW.plusHours(2));

        assertEquals(OrderType.SCHEDULED, order.getType());
        verify(orderRepository).save(order);
    }

    // ---------- US5.2: type-specific rules ----------

    @Test
    void expressOrderRequiresAnAdditionalDeliveryFee() {
        Order order = place(OrderType.EXPRESS, null);

        assertEquals(ExpressOrder.EXPRESS_FEE, order.getExtraDeliveryFee(), 0.001);
    }

    @Test
    void scheduledOrderInThePastIsRejected() {
        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> place(OrderType.SCHEDULED, NOW.minusHours(1)));

        assertEquals("Scheduled time must be in the future", ex.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void scheduledOrderWithoutATimeIsRejected() {
        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> place(OrderType.SCHEDULED, null));

        assertEquals("Scheduled time is required", ex.getMessage());
    }

    @Test
    void missingOrderTypeIsRejected() {
        InvalidOrderException ex = assertThrows(InvalidOrderException.class,
                () -> place(null, null));

        assertEquals("Order type is required", ex.getMessage());
    }
}