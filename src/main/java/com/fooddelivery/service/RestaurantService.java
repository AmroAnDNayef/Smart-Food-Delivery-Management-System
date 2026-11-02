package com.fooddelivery.service;

import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.repository.RestaurantRepository;
import java.util.List;
import java.util.stream.Collectors;

/** Business logic for browsing restaurants. */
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
}