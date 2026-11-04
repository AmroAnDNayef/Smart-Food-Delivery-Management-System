package com.fooddelivery.domain;

import java.util.ArrayList;
import java.util.List;

public class Restaurant {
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
}