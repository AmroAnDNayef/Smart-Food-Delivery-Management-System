package com.fooddelivery.service;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Order;

/** Assigns delivery drivers to orders. */
public class DriverAssignmentService {

    /**
     * Assigns a driver to an order and marks the driver as busy.
     *
     * @throws IllegalStateException if the driver is not available
     */
    public void assignDriver(Order order, Driver driver) {
        if (driver.getStatus() != DriverStatus.AVAILABLE) {
            throw new IllegalStateException("Driver is not available");
        }
        driver.setStatus(DriverStatus.BUSY);
        order.setDriver(driver);
    }
}