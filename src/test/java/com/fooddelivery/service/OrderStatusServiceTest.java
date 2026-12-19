package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import com.fooddelivery.domain.StandardOrder;
import com.fooddelivery.domain.User;
import com.fooddelivery.notification.OrderStatusObserver;
import com.fooddelivery.notification.OrderStatusPublisher;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.RestaurantRepository;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderStatusServiceTest {
    private OrderRepository orderRepository;
    private OrderService service;
    private Order order;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        service = new OrderService(orderRepository, mock(RestaurantRepository.class));

        Restaurant restaurant = new Restaurant("1", "Pizza Place", true);
        order = new StandardOrder("ORD-1",
                new User("sara", "1234", Role.CUSTOMER),
                restaurant,
                Collections.singletonList(
                        new OrderItem(new MenuItem("Margherita", 12.5, true), 2)),
                "Main Street 5",
                new Location(1, 1));
        when(orderRepository.findById("ORD-1")).thenReturn(Optional.of(order));
    }

    private void assertRejected(String expectedMessage, Runnable action) {
        InvalidOrderException ex = assertThrows(InvalidOrderException.class, action::run);
        assertEquals(expectedMessage, ex.getMessage());
    }

    @Test
    void validTransitionIsAccepted() {
        Order updated = service.updateStatus("ORD-1", OrderStatus.CONFIRMED);

        assertEquals(OrderStatus.CONFIRMED, updated.getStatus());
    }

    @Test
    void orderCanMoveThroughTheWholeLifecycle() {
        service.updateStatus("ORD-1", OrderStatus.CONFIRMED);
        service.updateStatus("ORD-1", OrderStatus.PREPARING);
        service.updateStatus("ORD-1", OrderStatus.READY);
        service.updateStatus("ORD-1", OrderStatus.OUT_FOR_DELIVERY);
        service.updateStatus("ORD-1", OrderStatus.DELIVERED);

        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void invalidTransitionIsRejected() {
        assertRejected("Cannot change status from PENDING to DELIVERED",
                () -> service.updateStatus("ORD-1", OrderStatus.DELIVERED));
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void skippingAStateIsRejected() {
        service.updateStatus("ORD-1", OrderStatus.CONFIRMED);

        assertRejected("Cannot change status from CONFIRMED to READY",
                () -> service.updateStatus("ORD-1", OrderStatus.READY));
    }

    @Test
    void deliveredOrdersCannotBeModified() {
        order.setStatus(OrderStatus.DELIVERED);

        assertRejected("Cannot change status from DELIVERED to PREPARING",
                () -> service.updateStatus("ORD-1", OrderStatus.PREPARING));
        assertRejected("Cannot change status from DELIVERED to CANCELLED",
                () -> service.updateStatus("ORD-1", OrderStatus.CANCELLED));
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void cancelledOrdersCannotBeModified() {
        service.updateStatus("ORD-1", OrderStatus.CANCELLED);

        assertRejected("Cannot change status from CANCELLED to CONFIRMED",
                () -> service.updateStatus("ORD-1", OrderStatus.CONFIRMED));
    }

    @Test
    void missingStatusIsRejected() {
        assertRejected("Status is required", () -> service.updateStatus("ORD-1", null));
    }

    @Test
    void unknownOrderIsRejected() {
        when(orderRepository.findById("ORD-99")).thenReturn(Optional.empty());

        assertRejected("Order not found",
                () -> service.updateStatus("ORD-99", OrderStatus.CONFIRMED));
    }

    @Test
    void observersAreNotifiedWhenStatusChanges() {
        OrderStatusPublisher publisher = new OrderStatusPublisher();
        OrderStatusObserver observer = mock(OrderStatusObserver.class);
        publisher.addObserver(observer);
        OrderService notifyingService = new OrderService(orderRepository,
                mock(RestaurantRepository.class), LocalDateTime::now, publisher);

        notifyingService.updateStatus("ORD-1", OrderStatus.CONFIRMED);

        verify(observer).onStatusChanged(order, OrderStatus.PENDING, OrderStatus.CONFIRMED);
    }

    @Test
    void observersAreNotifiedWhenOrderIsCancelled() {
        OrderStatusPublisher publisher = new OrderStatusPublisher();
        OrderStatusObserver observer = mock(OrderStatusObserver.class);
        publisher.addObserver(observer);
        OrderService notifyingService = new OrderService(orderRepository,
                mock(RestaurantRepository.class), LocalDateTime::now, publisher);

        notifyingService.cancelOrder("ORD-1");

        verify(observer).onStatusChanged(order, OrderStatus.PENDING, OrderStatus.CANCELLED);
    }

    @Test
    void observersAreNotNotifiedForInvalidTransition() {
        OrderStatusPublisher publisher = new OrderStatusPublisher();
        OrderStatusObserver observer = mock(OrderStatusObserver.class);
        publisher.addObserver(observer);
        OrderService notifyingService = new OrderService(orderRepository,
                mock(RestaurantRepository.class), LocalDateTime::now, publisher);

        assertThrows(InvalidOrderException.class,
                () -> notifyingService.updateStatus("ORD-1", OrderStatus.DELIVERED));

        verify(observer, never()).onStatusChanged(order, OrderStatus.PENDING, OrderStatus.DELIVERED);
    }
}
