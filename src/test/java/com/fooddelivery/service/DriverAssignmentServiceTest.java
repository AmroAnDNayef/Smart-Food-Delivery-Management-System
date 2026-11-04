package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DriverAssignmentServiceTest {
    private DriverAssignmentService service;
    private Order order;
    private Driver driver;

    @BeforeEach
    void setUp() {
        service = new DriverAssignmentService();
        order = mock(Order.class);
        driver = new Driver("d1", "Ali");
    }

    @Test
    void availableDriverCanBeAssigned() {
        service.assignDriver(order, driver);
        verify(order).setDriver(driver);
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
        verify(order, never()).setDriver(any());
    }
}