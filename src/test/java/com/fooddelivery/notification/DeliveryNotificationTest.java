package com.fooddelivery.notification;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.service.DriverAssignmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeliveryNotificationTest {
    private NotificationService notificationService;
    private Order order;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        order = mock(Order.class);
    }

    @Test
    void customerIsNotifiedWhenDriverIsAssigned() {
        DriverAssignmentService service = new DriverAssignmentService(notificationService);
        Driver driver = new Driver("d1", "Ali");

        service.assignDriver(order, driver);

        verify(notificationService)
                .send("Driver Ali has been assigned to your order");
    }

    @Test
    void customerIsNotNotifiedWhenAssignmentFails() {
        DriverAssignmentService service = new DriverAssignmentService(notificationService);
        Driver driver = new Driver("d1", "Ali");
        driver.setStatus(DriverStatus.BUSY);

        try {
            service.assignDriver(order, driver);
        } catch (IllegalStateException expected) {
            // expected: driver is busy
        }

        verify(notificationService, never()).send(anyString());
    }

    @Test
    void customerIsNotifiedWhenOrderIsOutForDelivery() {
        OrderStatusPublisher publisher = new OrderStatusPublisher();
        publisher.addObserver(new CustomerNotificationObserver(notificationService));
        when(order.getStatus()).thenReturn(OrderStatus.PENDING);

        publisher.changeStatus(order, OrderStatus.OUT_FOR_DELIVERY);

        verify(notificationService).send("Your order is out for delivery");
    }

    @Test
    void customerIsNotifiedWhenOrderIsDelivered() {
        OrderStatusPublisher publisher = new OrderStatusPublisher();
        publisher.addObserver(new CustomerNotificationObserver(notificationService));
        when(order.getStatus()).thenReturn(OrderStatus.OUT_FOR_DELIVERY);

        publisher.changeStatus(order, OrderStatus.DELIVERED);

        verify(notificationService).send("Your order has been delivered");
    }

    @Test
    void otherStatusChangesDoNotNotifyTheCustomer() {
        OrderStatusPublisher publisher = new OrderStatusPublisher();
        publisher.addObserver(new CustomerNotificationObserver(notificationService));
        when(order.getStatus()).thenReturn(OrderStatus.PENDING);

        publisher.changeStatus(order, OrderStatus.CANCELLED);

        verify(notificationService, never()).send(anyString());
    }
}