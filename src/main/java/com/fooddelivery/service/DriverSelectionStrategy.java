package com.fooddelivery.service;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.Location;
import java.util.List;
import java.util.Optional;

/** Strategy for choosing a driver from a list of eligible drivers. */
public interface DriverSelectionStrategy {

    /**
     * Picks a driver for a pickup point.
     *
     * @return the chosen driver, or empty if the list is empty
     */
    Optional<Driver> select(List<Driver> eligibleDrivers, Location pickup);
}