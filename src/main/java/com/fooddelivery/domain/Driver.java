package com.fooddelivery.domain;

/** A delivery driver. */
public class Driver {
    private final String id;
    private final String name;
    private DriverStatus status;

    public Driver(String id, String name) {
        this.id = id;
        this.name = name;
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
}