package com.fooddelivery.service;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.Location;
import java.util.List;
import java.util.Optional;

public interface DriverSelectionStrategy {


    Optional<Driver> select(List<Driver> eligibleDrivers, Location pickup);
}