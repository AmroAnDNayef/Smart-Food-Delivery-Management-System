package com.fooddelivery.service;

import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.repository.RestaurantRepository;
import java.util.List;
import java.util.stream.Collectors;

public class RestaurantService {
    private final RestaurantRepository repository;

    public RestaurantService(RestaurantRepository repository) {
        this.repository = repository;
    }

    public List<Restaurant> getOpenRestaurants() {
        return repository.findAll().stream()
                .filter(Restaurant::isOpen)
                .collect(Collectors.toList());
    }


    public List<MenuItem> getAvailableMenu(String restaurantId) {
        Restaurant restaurant = repository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));
        return restaurant.getMenu().stream()
                .filter(MenuItem::isAvailable)
                .collect(Collectors.toList());
    }
}