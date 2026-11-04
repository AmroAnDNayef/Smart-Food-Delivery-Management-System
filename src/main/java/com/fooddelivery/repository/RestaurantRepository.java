package com.fooddelivery.repository;

import com.fooddelivery.domain.Restaurant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RestaurantRepository {
    private final Map<String, Restaurant> restaurants = new LinkedHashMap<>();

    public void save(Restaurant restaurant) {
        restaurants.put(restaurant.getId(), restaurant);
    }

    public List<Restaurant> findAll() {
        return new ArrayList<>(restaurants.values());
    }

    public Optional<Restaurant> findById(String id) {
        return Optional.ofNullable(restaurants.get(id));
    }
}