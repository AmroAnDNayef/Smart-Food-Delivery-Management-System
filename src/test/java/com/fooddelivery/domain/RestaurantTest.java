package com.fooddelivery.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RestaurantTest {
    private static final double DELTA = 0.001;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant("1", "Pizza Place", true);
    }

    @Test
    void restaurantHasDefaults() {
        assertEquals("1", restaurant.getId());
        assertEquals("Pizza Place", restaurant.getName());
        assertEquals(10.0, restaurant.getDeliveryRadius(), DELTA);
        assertEquals(0.0, restaurant.getMinimumOrderValue(), DELTA);
        assertEquals(0.0, restaurant.getLocation().getX(), DELTA);
        assertEquals(0.0, restaurant.getLocation().getY(), DELTA);
    }

    @Test
    void idAndNameAreRequired() {
        assertThrows(IllegalArgumentException.class, () -> new Restaurant(null, "Pizza", true));
        assertThrows(IllegalArgumentException.class, () -> new Restaurant(" ", "Pizza", true));
        assertThrows(IllegalArgumentException.class, () -> new Restaurant("1", null, true));
        assertThrows(IllegalArgumentException.class, () -> new Restaurant("1", "  ", true));
    }

    @Test
    void openStatusCanBeChanged() {
        restaurant.setOpen(false);

        assertFalse(restaurant.isOpen());
    }

    @Test
    void addressInsideTheDeliveryZoneIsAccepted() {
        assertTrue(restaurant.isWithinDeliveryZone(new Location(3, 4)));
    }

    @Test
    void addressExactlyOnTheZoneBoundaryIsAccepted() {
        // distance from (0,0) to (6,8) is exactly 10
        assertTrue(restaurant.isWithinDeliveryZone(new Location(6, 8)));
    }

    @Test
    void addressOutsideTheDeliveryZoneIsRejected() {
        assertFalse(restaurant.isWithinDeliveryZone(new Location(10, 10)));
    }

    @Test
    void deliveryZoneFollowsTheRestaurantLocationAndRadius() {
        restaurant.setLocation(new Location(100, 100));
        restaurant.setDeliveryRadius(2);

        assertTrue(restaurant.isWithinDeliveryZone(new Location(101, 101)));
        assertFalse(restaurant.isWithinDeliveryZone(new Location(0, 0)));
    }

    @Test
    void minimumOrderValueCanBeSet() {
        restaurant.setMinimumOrderValue(15.0);

        assertEquals(15.0, restaurant.getMinimumOrderValue(), DELTA);
    }

    @Test
    void invalidRestaurantSettingsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> restaurant.setLocation(null));
        assertThrows(IllegalArgumentException.class, () -> restaurant.setDeliveryRadius(-1));
        assertThrows(IllegalArgumentException.class, () -> restaurant.setMinimumOrderValue(-1));
        assertThrows(IllegalArgumentException.class, () -> restaurant.addMenuItem(null));
    }

    @Test
    void menuItemsAreAdded() {
        MenuItem pizza = new MenuItem("Margherita", 12.5, true);
        restaurant.addMenuItem(pizza);

        assertEquals(1, restaurant.getMenu().size());
        assertTrue(restaurant.getMenu().contains(pizza));
    }
}