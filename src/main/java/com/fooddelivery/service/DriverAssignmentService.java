package com.fooddelivery.service;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.Order;
import com.fooddelivery.notification.NotificationService;
import java.util.List;
import java.util.stream.Collectors;

public class DriverAssignmentService {
    private final NotificationService notificationService;

    public DriverAssignmentService() {
        this(message -> { });
    }

    public DriverAssignmentService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void assignDriver(Order order, Driver driver) {
        if (driver.getStatus() != DriverStatus.AVAILABLE) {
            throw new IllegalStateException("Driver is not available");
        }
        driver.setStatus(DriverStatus.BUSY);
        order.setDriver(driver);
        notificationService.send("Driver " + driver.getName() + " has been assigned to your order");
    }

    /**
     * Picks a driver with the given strategy and assigns them to the order.
     * Only available drivers who can deliver the order are considered.
     *
     * @return the assigned driver
     * @throws IllegalStateException if no eligible driver is available
     */
    public Driver assignDriver(Order order, List<Driver> drivers, Location pickup,
                               DriverSelectionStrategy strategy) {
        List<Driver> eligible = drivers.stream()
                .filter(Driver::isAvailable)
                .filter(d -> d.canDeliver(order))
                .collect(Collectors.toList());
        Driver chosen = strategy.select(eligible, pickup)
                .orElseThrow(() -> new IllegalStateException("No driver available"));
        assignDriver(order, chosen);
        return chosen;
    }
}