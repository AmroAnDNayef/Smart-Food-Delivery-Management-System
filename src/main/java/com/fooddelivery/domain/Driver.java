package com.fooddelivery.domain;

public abstract class Driver {
    private final String id;
    private final String name;
    private Location location;
    private DriverStatus status = DriverStatus.AVAILABLE;

    public Driver(String id, String name, Location location) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Driver id is required");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Driver name is required");
        }
        if (location == null) {
            throw new IllegalArgumentException("Driver location is required");
        }
        this.id = id;
        this.name = name;
        this.location = location;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        if (location == null) {
            throw new IllegalArgumentException("Driver location is required");
        }
        this.location = location;
    }

    public DriverStatus getStatus() {
        return status;
    }

    public void setStatus(DriverStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Driver status is required");
        }
        this.status = status;
    }

    public boolean isAvailable() {
        return status == DriverStatus.AVAILABLE;
    }

    public abstract double getMaxDistance();

    public abstract int getMaxItems();

    public boolean canDeliver(Order order) {
        double distance = order.getRestaurant().getLocation()
                .distanceTo(order.getDeliveryLocation());
        return distance <= getMaxDistance() && order.getTotalQuantity() <= getMaxItems();
    }
    public abstract double getSpeedKmh();
}