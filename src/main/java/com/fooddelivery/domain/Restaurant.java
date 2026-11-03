package com.fooddelivery.domain;

import java.util.ArrayList;
import java.util.List;

/** A restaurant that customers can order from. */
public class Restaurant {
    private final String id;
    private final String name;
    private boolean open;
    private final List<MenuItem> menu = new ArrayList<>();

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

    public void addMenuItem(MenuItem item) {
        menu.add(item);
    }

    /** Returns a copy of the full menu, including unavailable items. */
    public List<MenuItem> getMenu() {
        return new ArrayList<>(menu);
    }
}