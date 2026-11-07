package com.fooddelivery.service;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.Order;
import com.fooddelivery.notification.NotificationService;
import java.util.List;
import java.util.stream.Collectors;

/**



 * {@link DriverSelectionStrategy}
 */
public class DriverAssignmentService {


    private final NotificationService notificationService;


    public DriverAssignmentService() {
        this(message -> { });
    }

    /**

     *
     * @param notificationService
     */
    public DriverAssignmentService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**

     *
     * @param order
     * @param driver
     * @throws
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
     *
     *
     *
     * @param order
     * @param drivers
     * @param pickup
     * @param strategy
     * @return
     * @throws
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