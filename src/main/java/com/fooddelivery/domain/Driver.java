package com.fooddelivery.domain;

/** A delivery driver. */
public class Driver {
    private final String id;
    private final String name;
    private DriverStatus status;
    private Location location;
    private final double speedKmh;

    public Driver(String id, String name) {
        this(id, name, new Location(0, 0), 30);
    }

    public Driver(String id, String name, Location location, double speedKmh) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.speedKmh = speedKmh;
        this.status = DriverStatus.AVAILABLE;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public DriverStatus getStatus() {
        return status;
    }

    public void setStatus(DriverStatus status) {
        this.status = status;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public double getSpeedKmh() {
        return speedKmh;
    }
}