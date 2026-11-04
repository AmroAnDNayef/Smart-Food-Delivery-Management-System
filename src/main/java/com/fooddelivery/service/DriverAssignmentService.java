package com.fooddelivery.service;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.Order;
import java.util.List;
import java.util.stream.Collectors;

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

    /**
     * Picks a driver with the given strategy and assigns them to the order.
     * Only available drivers are considered.
     *
     * @return the assigned driver
     * @throws IllegalStateException if no driver is available
     */
    public Driver assignDriver(Order order, List<Driver> drivers, Location pickup,
                               DriverSelectionStrategy strategy) {
        List<Driver> eligible = drivers.stream()
                .filter(d -> d.getStatus() == DriverStatus.AVAILABLE)
                .collect(Collectors.toList());
        Driver chosen = strategy.select(eligible, pickup)
                .orElseThrow(() -> new IllegalStateException("No driver available"));
        assignDriver(order, chosen);
        return chosen;
    }
}