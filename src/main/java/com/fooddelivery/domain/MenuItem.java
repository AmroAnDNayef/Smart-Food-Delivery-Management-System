package com.fooddelivery.domain;

/** An item on a restaurant's menu. */
public class MenuItem {
    private final String name;
    private final double price;
    private boolean available;

    public MenuItem(String name, double price, boolean available) {
        this.name = name;
        this.price = price;
        this.available = available;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}