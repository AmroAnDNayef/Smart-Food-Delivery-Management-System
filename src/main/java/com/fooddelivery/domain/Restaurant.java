package com.fooddelivery.domain;

import java.util.ArrayList;
import java.util.List;

public class Restaurant {
    private Location location = new Location(0, 0);
    private double deliveryRadius = 10;
    private double minimumOrderValue = 0;
    private final String id;
    private final String name;
    private boolean open;
    private final List<MenuItem> menu = new ArrayList<>();

    public Restaurant(String id, String name, boolean open) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Restaurant id is required");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Restaurant name is required");
        }
        this.id = id;
        this.name = name;
        this.open = open;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public void addMenuItem(MenuItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Menu item is required");
        }
        menu.add(item);
    }

    public List<MenuItem> getMenu() {
        return new ArrayList<>(menu);
    }
    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        if (location == null) {
            throw new IllegalArgumentException("Location is required");
        }
        this.location = location;
    }

    public double getDeliveryRadius() {
        return deliveryRadius;
    }

    public void setDeliveryRadius(double deliveryRadius) {
        if (deliveryRadius < 0) {
            throw new IllegalArgumentException("Delivery radius cannot be negative");
        }
        this.deliveryRadius = deliveryRadius;
    }

    public double getMinimumOrderValue() {
        return minimumOrderValue;
    }

    public void setMinimumOrderValue(double minimumOrderValue) {
        if (minimumOrderValue < 0) {
            throw new IllegalArgumentException("Minimum order value cannot be negative");
        }
        this.minimumOrderValue = minimumOrderValue;
    }

    public boolean isWithinDeliveryZone(Location customerLocation) {
        return location.distanceTo(customerLocation) <= deliveryRadius;
    }
}