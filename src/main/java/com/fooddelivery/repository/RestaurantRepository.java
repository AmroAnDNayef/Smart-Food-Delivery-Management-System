package com.fooddelivery.repository;

import com.fooddelivery.domain.Restaurant;
import java.util.ArrayList;
import java.util.List;

/** In-memory storage for restaurants. */
public class RestaurantRepository {
    private final List<Restaurant> restaurants = new ArrayList<>();

    public void save(Restaurant restaurant) {
        restaurants.add(restaurant);
    }

    public List<Restaurant> findAll() {
        return new ArrayList<>(restaurants);
    }
}