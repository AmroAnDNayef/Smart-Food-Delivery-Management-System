package com.fooddelivery.domain;

public class BicycleDriver extends Driver {
    public BicycleDriver(String id, String name, Location location) {
        super(id, name, location);
    }

    @Override
    public double getMaxDistance() {
        return 3;
    }

    @Override
    public int getMaxItems() {
        return 5;
    }
    @Override
    public double getSpeedKmh() {
        return 15;
    }
}