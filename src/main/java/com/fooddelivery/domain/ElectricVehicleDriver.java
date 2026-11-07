package com.fooddelivery.domain;

public class ElectricVehicleDriver extends Driver {
    private static final double KM_PER_BATTERY_PERCENT = 0.4;
    private final int batteryPercent;

    public ElectricVehicleDriver(String id, String name, Location location, int batteryPercent) {
        super(id, name, location);
        if (batteryPercent < 0 || batteryPercent > 100) {
            throw new IllegalArgumentException("Battery must be between 0 and 100");
        }
        this.batteryPercent = batteryPercent;
    }

    public int getBatteryPercent() {
        return batteryPercent;
    }

    public double getRange() {
        return batteryPercent * KM_PER_BATTERY_PERCENT;
    }

    @Override
    public double getMaxDistance() {
        return 20;
    }

    @Override
    public int getMaxItems() {
        return 15;
    }

    @Override
    public boolean canDeliver(Order order) {
        double distance = order.getRestaurant().getLocation()
                .distanceTo(order.getDeliveryLocation());
        return super.canDeliver(order) && distance <= getRange();
    }
    @Override
    public double getSpeedKmh() {
        return 45;
    }
}