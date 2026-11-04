package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.Location;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class DriverSelectionStrategyTest {
    private final Location pickup = new Location(0, 0);
    // close but slow: distance 2, time 0.2
    private final Driver close = new Driver("d1", "Close", new Location(2, 0), 10);
    // far but fast: distance 6, time 0.1
    private final Driver fast = new Driver("d2", "Fast", new Location(6, 0), 60);

    @Test
    void nearestStrategyPicksClosestDriver() {
        Driver chosen = new NearestDriverStrategy()
                .select(Arrays.asList(close, fast), pickup).get();
        assertEquals(close, chosen);
    }

    @Test
    void fastestStrategyPicksQuickestDriver() {
        Driver chosen = new FastestDriverStrategy()
                .select(Arrays.asList(close, fast), pickup).get();
        assertEquals(fast, chosen);
    }

    @Test
    void emptyListGivesNoDriver() {
        assertTrue(new NearestDriverStrategy()
                .select(Collections.emptyList(), pickup).isEmpty());
        assertTrue(new FastestDriverStrategy()
                .select(Collections.emptyList(), pickup).isEmpty());
    }
}