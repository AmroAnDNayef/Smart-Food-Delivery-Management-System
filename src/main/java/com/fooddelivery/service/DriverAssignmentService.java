package com.fooddelivery.service;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.Order;
import com.fooddelivery.notification.NotificationService;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Assigns delivery drivers to orders. Supports direct assignment of a given
 * driver, and smart assignment where the driver is picked by a pluggable
 * {@link DriverSelectionStrategy} among the eligible drivers.
 */
public class DriverAssignmentService {

    private final NotificationService notificationService;

    /**
     * Creates a service with a no-op notification service.
     */
    public DriverAssignmentService() {
        this(message -> { });
    }

    /**
     * Creates a service that sends a notification whenever a driver is assigned.
     *
     * @param notificationService the service used to notify the customer
     */
    public DriverAssignmentService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Assigns the given driver to the order, marks the driver as busy and
     * notifies the customer.
     *
     * @param order  the order to assign
     * @param driver the driver to assign
     * @throws IllegalStateException if the driver is not available
     */
    public void assignDriver(Order order, Driver driver) {
        if (driver.getStatus() != DriverStatus.AVAILABLE) {
            throw new IllegalStateException("Driver is not available");
        }
        driver.setStatus(DriverStatus.BUSY);
        order.setDriver(driver);
        notificationService.send("Driver " + driver.getName() + " has been assigned to your order");
    }

    /**
     * Selects a driver using the given strategy among the eligible drivers and
     * assigns him to the order. A driver is eligible if he is available and the
     * delivery distance does not exceed his maximum delivery distance.
     *
     * @param order    the order to assign
     * @param drivers  all known drivers
     * @param pickup   the pickup location (the restaurant)
     * @param strategy the strategy used to choose among eligible drivers
     * @return the driver that was assigned
     * @throws IllegalStateException if no eligible driver is available
     */
    public Driver assignDriver(Order order, List<Driver> drivers, Location pickup,
                               DriverSelectionStrategy strategy) {
        double deliveryDistance = pickup.distanceTo(order.getDeliveryLocation()); // ⚠️ غيّر الاسم لو لزم

        List<Driver> eligible = drivers.stream()
                .filter(d -> d.getStatus() == DriverStatus.AVAILABLE)
                .filter(d -> deliveryDistance <= d.getMaxDistance())
                .collect(Collectors.toList());

        Driver chosen = strategy.select(eligible, pickup)
                .orElseThrow(() -> new IllegalStateException("No driver available"));
        assignDriver(order, chosen);
        return chosen;
    }
}