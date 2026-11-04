package com.fooddelivery.notification;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderStatusNotificationTest {
    private OrderStatusPublisher publisher;
    private NotificationService notificationService;
    private Order order;

    @BeforeEach
    void setUp() {
        publisher = new OrderStatusPublisher();
        notificationService = mock(NotificationService.class);
        order = mock(Order.class);
        when(order.getStatus()).thenReturn(OrderStatus.PENDING);
        publisher.addObserver(new NotificationObserver(notificationService));
    }

    @Test
    void notificationIsGeneratedWhenStatusChanges() {
        publisher.changeStatus(order, OrderStatus.CANCELLED);

        verify(order).setStatus(OrderStatus.CANCELLED);
        verify(notificationService)
                .send("Order status changed from PENDING to CANCELLED");
    }

    @Test
    void noNotificationWhenStatusIsUnchanged() {
        publisher.changeStatus(order, OrderStatus.PENDING);

        verify(order, never()).setStatus(any());
        verify(notificationService, never()).send(anyString());
    }

    @Test
    void allObserversAreNotified() {
        OrderStatusObserver second = mock(OrderStatusObserver.class);
        publisher.addObserver(second);

        publisher.changeStatus(order, OrderStatus.CANCELLED);

        verify(notificationService).send(anyString());
        verify(second).onStatusChanged(order, OrderStatus.PENDING, OrderStatus.CANCELLED);
    }

    @Test
    void removedObserverIsNotNotified() {
        OrderStatusObserver second = mock(OrderStatusObserver.class);
        publisher.addObserver(second);
        publisher.removeObserver(second);

        publisher.changeStatus(order, OrderStatus.CANCELLED);

        verify(second, never()).onStatusChanged(any(), any(), any());
    }
}