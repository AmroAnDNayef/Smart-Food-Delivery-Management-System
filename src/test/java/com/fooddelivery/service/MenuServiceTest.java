package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.repository.RestaurantRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MenuServiceTest {
    private RestaurantService service;
    private MenuItem pizza;
    private MenuItem soldOut;

    @BeforeEach
    void setUp() {
        RestaurantRepository repo = new RestaurantRepository();
        Restaurant restaurant = new Restaurant("1", "Pizza Place", true);
        pizza = new MenuItem("Margherita", 12.5, true);
        soldOut = new MenuItem("Truffle Pizza", 25.0, false);
        restaurant.addMenuItem(pizza);
        restaurant.addMenuItem(soldOut);
        repo.save(restaurant);
        service = new RestaurantService(repo);
    }

    @Test
    void availableMenuItemsAreDisplayed() {
        assertTrue(service.getAvailableMenu("1").contains(pizza));
    }

    @Test
    void unavailableMenuItemsAreHidden() {
        assertFalse(service.getAvailableMenu("1").contains(soldOut));
    }

    @Test
    void itemPriceIsDisplayedCorrectly() {
        List<MenuItem> menu = service.getAvailableMenu("1");
        assertEquals(12.5, menu.get(0).getPrice(), 0.001);
    }

    @Test
    void unknownRestaurantIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.getAvailableMenu("99"));
    }
}