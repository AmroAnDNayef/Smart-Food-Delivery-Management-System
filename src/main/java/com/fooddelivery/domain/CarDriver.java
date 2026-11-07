package com.fooddelivery.domain;

public class CarDriver extends Driver {
    public CarDriver(String id, String name, Location location) {
        super(id, name, location);
    }

    @Override
    public double getMaxDistance() {
        return 25;
    }

    @Override
    public int getMaxItems() {
        return 30;
    }
    @Override
    public double getSpeedKmh() {
        return 50;
    }
}