package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.repository.RestaurantRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RestaurantServiceTest {
    private RestaurantService service;
    private Restaurant open;
    private Restaurant closed;

    @BeforeEach
    void setUp() {
        RestaurantRepository repo = new RestaurantRepository();
        open = new Restaurant("1", "Pizza Place", true);
        closed = new Restaurant("2", "Burger Spot", false);
        repo.save(open);
        repo.save(closed);
        service = new RestaurantService(repo);
    }

    @Test
    void openRestaurantsAreDisplayed() {
        assertTrue(service.getOpenRestaurants().contains(open));
    }

    @Test
    void closedRestaurantsAreHidden() {
        assertFalse(service.getOpenRestaurants().contains(closed));
    }

    @Test
    void returnsEmptyListWhenAllClosed() {
        open.setOpen(false);
        List<Restaurant> result = service.getOpenRestaurants();
        assertTrue(result.isEmpty());
    }
}