package com.fooddelivery.service;

import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.repository.RestaurantRepository;
import java.util.List;
import java.util.stream.Collectors;

/** Business logic for browsing restaurants and their menus. */
public class RestaurantService {
    private final RestaurantRepository repository;

    public RestaurantService(RestaurantRepository repository) {
        this.repository = repository;
    }

    /** Returns only restaurants that are currently open. */
    public List<Restaurant> getOpenRestaurants() {
        return repository.findAll().stream()
                .filter(Restaurant::isOpen)
                .collect(Collectors.toList());
    }

    /**
     * Returns the available menu items of a restaurant.
     *
     * @throws IllegalArgumentException if the restaurant does not exist
     */
    public List<MenuItem> getAvailableMenu(String restaurantId) {
        Restaurant restaurant = repository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));
        return restaurant.getMenu().stream()
                .filter(MenuItem::isAvailable)
                .collect(Collectors.toList());
    }
}