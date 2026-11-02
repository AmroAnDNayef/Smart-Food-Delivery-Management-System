package com.fooddelivery.domain;

/** A restaurant that customers can order from. */
public class Restaurant {
    private final String id;
    private final String name;
    private boolean open;

    public Restaurant(String id, String name, boolean open) {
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
}