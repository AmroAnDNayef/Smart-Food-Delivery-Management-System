package com.fooddelivery.notification;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fooddelivery.domain.CarDriver;
import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link RestaurantNotificationObserver} and
 * {@link DriverNotificationObserver}. The notification services are mocked
 * with Mockito.
 */
class RestaurantAndDriverObserverTest {

    private NotificationService restaurantService;
    private NotificationService driverService;
    private NotificationService customerService;
    private RestaurantNotificationObserver restaurantObserver;
    private DriverNotificationObserver driverObserver;
    private Order order;

    @BeforeEach
    void setUp() {
        restaurantService = mock(NotificationService.class);
        driverService = mock(NotificationService.class);
        customerService = mock(NotificationService.class);
        restaurantObserver = new RestaurantNotificationObserver(restaurantService);
        driverObserver = new DriverNotificationObserver(driverService);

        order = mock(Order.class);
        when(order.getId()).thenReturn("ORD-1");
        Driver driver = new CarDriver("d1", "Ali", new Location(0, 0));
        when(order.getDriver()).thenReturn(driver);
    }

    // ---------- restaurant ----------

    @Test
    void restaurantIsToldToPrepareWhenOrderIsConfirmed() {
        restaurantObserver.onStatusChanged(order, OrderStatus.PENDING, OrderStatus.CONFIRMED);
        verify(restaurantService).send("Order ORD-1 is confirmed, start preparing it");
    }

    @Test
    void restaurantIsNotifiedWhenOrderIsCancelled() {
        restaurantObserver.onStatusChanged(order, OrderStatus.PENDING, OrderStatus.CANCELLED);
        verify(restaurantService).send("Order ORD-1 was cancelled");
    }

    @Test
    void restaurantIsNotifiedWhenDriverPicksUpOrder() {
        restaurantObserver.onStatusChanged(order, OrderStatus.READY, OrderStatus.OUT_FOR_DELIVERY);
        verify(restaurantService).send("Order ORD-1 was picked up by the driver");
    }

    @Test
    void restaurantIgnoresOtherStatuses() {
        restaurantObserver.onStatusChanged(order, OrderStatus.CONFIRMED, OrderStatus.PREPARING);
        restaurantObserver.onStatusChanged(order, OrderStatus.PREPARING, OrderStatus.READY);
        restaurantObserver.onStatusChanged(order, OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED);
        verify(restaurantService, never()).send(anyString());
    }

    // ---------- driver ----------

    @Test
    void driverIsNotifiedWhenOrderIsReadyForPickup() {
        driverObserver.onStatusChanged(order, OrderStatus.PREPARING, OrderStatus.READY);
        verify(driverService).send("Driver Ali: order ORD-1 is ready for pickup");
    }

    @Test
    void driverIsNotifiedWhenOrderIsCancelled() {
        driverObserver.onStatusChanged(order, OrderStatus.PENDING, OrderStatus.CANCELLED);
        verify(driverService).send("Driver Ali: order ORD-1 was cancelled");
    }

    @Test
    void driverIgnoresOtherStatuses() {
        driverObserver.onStatusChanged(order, OrderStatus.PENDING, OrderStatus.CONFIRMED);
        driverObserver.onStatusChanged(order, OrderStatus.READY, OrderStatus.OUT_FOR_DELIVERY);
        verify(driverService, never()).send(anyString());
    }

    @Test
    void noDriverNotificationWhenNoDriverIsAssigned() {
        when(order.getDriver()).thenReturn(null);
        driverObserver.onStatusChanged(order, OrderStatus.PREPARING, OrderStatus.READY);
        verify(driverService, never()).send(anyString());
    }

    // ---------- all observers together with the publisher ----------

    @Test
    void publisherNotifiesCustomerRestaurantAndDriverIndependently() {
        OrderStatusPublisher publisher = new OrderStatusPublisher();
        publisher.addObserver(new CustomerNotificationObserver(customerService));
        publisher.addObserver(restaurantObserver);
        publisher.addObserver(driverObserver);
        when(order.getStatus()).thenReturn(OrderStatus.READY);

        publisher.changeStatus(order, OrderStatus.OUT_FOR_DELIVERY);

        verify(customerService).send("Your order is out for delivery");
        verify(restaurantService).send("Order ORD-1 was picked up by the driver");
        verify(driverService, never()).send(anyString());
    }

    @Test
    void cancellationReachesRestaurantAndDriverButNotCustomerObserver() {
        OrderStatusPublisher publisher = new OrderStatusPublisher();
        publisher.addObserver(new CustomerNotificationObserver(customerService));
        publisher.addObserver(restaurantObserver);
        publisher.addObserver(driverObserver);
        when(order.getStatus()).thenReturn(OrderStatus.PENDING);

        publisher.changeStatus(order, OrderStatus.CANCELLED);

        verify(restaurantService).send("Order ORD-1 was cancelled");
        verify(driverService).send("Driver Ali: order ORD-1 was cancelled");
        verify(customerService, never()).send(anyString());
    }
}