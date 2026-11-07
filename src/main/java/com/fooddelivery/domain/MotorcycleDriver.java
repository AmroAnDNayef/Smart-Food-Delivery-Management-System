package com.fooddelivery.domain;

public class MotorcycleDriver extends Driver {
    public MotorcycleDriver(String id, String name, Location location) {
        super(id, name, location);
    }

    @Override
    public double getMaxDistance() {
        return 10;
    }

    @Override
    public int getMaxItems() {
        return 10;
    }
    @Override
    public double getSpeedKmh() {
        return 40;
    }
}