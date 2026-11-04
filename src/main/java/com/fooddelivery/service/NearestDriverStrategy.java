package com.fooddelivery.service;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.Location;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Chooses the driver closest to the pickup point. */
public class NearestDriverStrategy implements DriverSelectionStrategy {

    @Override
    public Optional<Driver> select(List<Driver> eligibleDrivers, Location pickup) {
        return eligibleDrivers.stream()
                .min(Comparator.comparingDouble(d -> d.getLocation().distanceTo(pickup)));
    }
}