package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.fooddelivery.domain.BicycleDriver;
import com.fooddelivery.domain.CarDriver;
import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.ElectricVehicleDriver;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.Role;
import com.fooddelivery.domain.User;
import com.fooddelivery.notification.NotificationService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DriverAssignmentStrategyTest {
    private DriverAssignmentService service;
    private Order order;
    private Location pickup;
    private Driver close;
    private Driver fast;
    private List<Driver> drivers;

    @BeforeEach
    void setUp() {
        NotificationService notificationService = mock(NotificationService.class);
        service = new DriverAssignmentService(notificationService);
        pickup = new Location(0, 0);
        order = createOrder(new Location(1, 1));
        close = new BicycleDriver("d1", "Close", new Location(2, 0));
        fast = new CarDriver("d2", "Fast", new Location(6, 0));
        drivers = Arrays.asList(close, fast);
    }

    private Order createOrder(Location deliveryLocation) {
        User customer = new User("sara", "1234", Role.CUSTOMER);
        Restaurant restaurant = new Restaurant("r1", "Pizza Place", true);
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(new MenuItem("Pizza", 20.0, true), 1));
        return new Order("ORD-1", customer, restaurant, items, "Street 1", deliveryLocation);
    }

    @Test
    void nearestStrategyIsApplied() {
        Driver chosen = service.assignDriver(order, drivers, pickup, new NearestDriverStrategy());

        assertEquals(close, chosen);
        assertSame(close, order.getDriver());
    }

    @Test
    void fastestStrategyIsApplied() {
        Driver chosen = service.assignDriver(order, drivers, pickup, new FastestDriverStrategy());

        assertEquals(fast, chosen);
        assertSame(fast, order.getDriver());
    }

    @Test
    void busyDriversAreNotConsidered() {
        close.setStatus(DriverStatus.BUSY);

        Driver chosen = service.assignDriver(order, drivers, pickup, new NearestDriverStrategy());

        assertEquals(fast, chosen);
        assertEquals(DriverStatus.BUSY, fast.getStatus());
    }

    @Test
    void ineligibleDriversAreNotConsidered() {
        Order farOrder = createOrder(new Location(5, 5));

        Driver chosen = service.assignDriver(farOrder, drivers, pickup, new NearestDriverStrategy());

        assertEquals(fast, chosen);
        assertEquals(DriverStatus.AVAILABLE, close.getStatus());
    }

    @Test
    void assignmentIsRejectedWhenNoDriverIsAvailable() {
        close.setStatus(DriverStatus.BUSY);
        fast.setStatus(DriverStatus.BUSY);

        assertThrows(IllegalStateException.class,
                () -> service.assignDriver(order, drivers, pickup, new NearestDriverStrategy()));

        assertNull(order.getDriver());
    }

    @Test
    void electricDriverWithLowBatteryIsNotConsidered() {
        Order farOrder = createOrder(new Location(5, 5));
        Driver electric = new ElectricVehicleDriver("d3", "Electric", new Location(0, 1), 10);

        Driver chosen = service.assignDriver(farOrder, Arrays.asList(electric, fast), pickup,
                new NearestDriverStrategy());

        assertEquals(fast, chosen);
        assertEquals(DriverStatus.AVAILABLE, electric.getStatus());
    }

    @Test
    void bicycleIsNotConsideredForLargeOrders() {
        User customer = new User("sara", "1234", Role.CUSTOMER);
        Restaurant restaurant = new Restaurant("r1", "Pizza Place", true);
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(new MenuItem("Pizza", 20.0, true), 8));
        Order bigOrder = new Order("ORD-2", customer, restaurant, items, "Street 1", new Location(1, 1));

        Driver chosen = service.assignDriver(bigOrder, drivers, pickup, new NearestDriverStrategy());

        assertEquals(fast, chosen);
    }
}
