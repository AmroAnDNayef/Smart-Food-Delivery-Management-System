package com.fooddelivery.notification;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import com.fooddelivery.domain.CarDriver;
import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.Role;
import com.fooddelivery.domain.User;
import com.fooddelivery.service.DriverAssignmentService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
class DeliveryNotificationTest {
    private NotificationService notificationService;
    private Order order;
    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        order = createOrder();
    }
    private Order createOrder() {
        User customer = new User("sara", "1234", Role.CUSTOMER);
        Restaurant restaurant = new Restaurant("r1", "Pizza Place", true);
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(new MenuItem("Pizza", 20.0, true), 1));
        return new Order("ORD-1", customer, restaurant, items, "Street 1", new Location(1, 1));
    }
    @Test
    void customerIsNotifiedWhenDriverIsAssigned() {
        DriverAssignmentService service = new DriverAssignmentService(notificationService);
        Driver driver = new CarDriver("d1", "Ali", new Location(0, 0));
        service.assignDriver(order, driver);
        verify(notificationService)
                .send("Driver Ali has been assigned to your order");
    }
    @Test
    void customerIsNotNotifiedWhenAssignmentFails() {
        DriverAssignmentService service = new DriverAssignmentService(notificationService);
        Driver driver = new CarDriver("d1", "Ali", new Location(0, 0));
        driver.setStatus(DriverStatus.BUSY);
        assertThrows(IllegalStateException.class, () -> service.assignDriver(order, driver));
        verify(notificationService, never()).send(anyString());
    }

    @Test
    void customerIsNotifiedWhenOrderIsOutForDelivery() {
        OrderStatusPublisher publisher = new OrderStatusPublisher();
        publisher.addObserver(new CustomerNotificationObserver(notificationService));
        order.setStatus(OrderStatus.READY);

        publisher.changeStatus(order, OrderStatus.OUT_FOR_DELIVERY);

        verify(notificationService).send("Your order is out for delivery");
    }

    @Test
    void customerIsNotifiedWhenOrderIsDelivered() {
        OrderStatusPublisher publisher = new OrderStatusPublisher();
        publisher.addObserver(new CustomerNotificationObserver(notificationService));
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);

        publisher.changeStatus(order, OrderStatus.DELIVERED);

        verify(notificationService).send("Your order has been delivered");
    }

    @Test
    void otherStatusChangesDoNotNotifyTheCustomer() {
        OrderStatusPublisher publisher = new OrderStatusPublisher();
        publisher.addObserver(new CustomerNotificationObserver(notificationService));

        publisher.changeStatus(order, OrderStatus.CANCELLED);

        verify(notificationService, never()).send(anyString());
    }
}