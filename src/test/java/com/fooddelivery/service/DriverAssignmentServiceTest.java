package com.fooddelivery.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.Role;
import com.fooddelivery.domain.User;
import com.fooddelivery.notification.NotificationService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
class DriverAssignmentServiceTest {
    private NotificationService notificationService;
    private DriverAssignmentService service;
    private Order order;
    private Driver driver;
    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        service = new DriverAssignmentService(notificationService);
        User customer = new User("sara", "1234", Role.CUSTOMER);
        Restaurant restaurant = new Restaurant("r1", "Pizza Place", true);
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(new MenuItem("Pizza", 20.0, true), 1));
        order = new Order("ORD-1", customer, restaurant, items, "Street 1", new Location(1, 1));
        driver = new CarDriver("d1", "Ali", new Location(0, 0));
    }
    @Test
    void availableDriverCanBeAssigned() {
        service.assignDriver(order, driver);

        assertSame(driver, order.getDriver());
    }
    @Test
    void assignedDriverStatusChangesToBusy() {
        service.assignDriver(order, driver);
        assertEquals(DriverStatus.BUSY, driver.getStatus());
    }
    @Test
    void busyDriverCannotBeAssigned() {
        driver.setStatus(DriverStatus.BUSY);
        assertThrows(IllegalStateException.class,
                () -> service.assignDriver(order, driver));
        assertNull(order.getDriver());
    }
    @Test
    void customerIsNotifiedWhenDriverIsAssigned() {
        service.assignDriver(order, driver);
        verify(notificationService)
                .send("Driver Ali has been assigned to your order");
    }
    @Test
    void customerIsNotNotifiedWhenAssignmentFails() {
        driver.setStatus(DriverStatus.BUSY);
        assertThrows(IllegalStateException.class,
                () -> service.assignDriver(order, driver));
        verify(notificationService, never()).send(anyString());
    }
}