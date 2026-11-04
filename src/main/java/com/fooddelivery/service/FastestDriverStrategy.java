package com.fooddelivery.service;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.Location;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Chooses the driver who can reach the pickup point in the least time. */
public class FastestDriverStrategy implements DriverSelectionStrategy {

    @Override
    public Optional<Driver> select(List<Driver> eligibleDrivers, Location pickup) {
        return eligibleDrivers.stream()
                .min(Comparator.comparingDouble(d -> estimatedTime(d, pickup)));
    }

    private double estimatedTime(Driver driver, Location pickup) {
        return driver.getLocation().distanceTo(pickup) / driver.getSpeedKmh();
    }
}