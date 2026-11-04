package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.Order;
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
        service = new DriverAssignmentService();
        order = mock(Order.class);
        pickup = new Location(0, 0);
        close = new Driver("d1", "Close", new Location(2, 0), 10);
        fast = new Driver("d2", "Fast", new Location(6, 0), 60);
        drivers = Arrays.asList(close, fast);
    }

    @Test
    void nearestStrategyIsApplied() {
        Driver chosen = service.assignDriver(order, drivers, pickup, new NearestDriverStrategy());
        assertEquals(close, chosen);
        verify(order).setDriver(close);
    }

    @Test
    void fastestStrategyIsApplied() {
        Driver chosen = service.assignDriver(order, drivers, pickup, new FastestDriverStrategy());
        assertEquals(fast, chosen);
        verify(order).setDriver(fast);
    }

    @Test
    void busyDriversAreNotConsidered() {
        close.setStatus(DriverStatus.BUSY);
        Driver chosen = service.assignDriver(order, drivers, pickup, new NearestDriverStrategy());
        assertEquals(fast, chosen);
        assertEquals(DriverStatus.BUSY, fast.getStatus());
    }

    @Test
    void assignmentIsRejectedWhenNoDriverIsAvailable() {
        close.setStatus(DriverStatus.BUSY);
        fast.setStatus(DriverStatus.BUSY);
        assertThrows(IllegalStateException.class,
                () -> service.assignDriver(order, drivers, pickup, new NearestDriverStrategy()));
        verify(order, never()).setDriver(any());
    }
}