package com.fooddelivery.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class DriverTypesTest {
    private static final double DELTA = 0.001;
    private final Location start = new Location(0, 0);

    /** Builds an order from a restaurant at (0,0) to the given destination. */
    private Order orderTo(Location destination, int quantity) {
        Restaurant restaurant = new Restaurant("1", "Pizza Place", true);
        List<OrderItem> items = Collections.singletonList(
                new OrderItem(new MenuItem("Pizza", 10.0, true), quantity));
        return new StandardOrder("ORD-1", new User("sara", "1234", Role.CUSTOMER),
                restaurant, items, "Main Street 5", destination);
    }

    // ---------- Motorcycle driver (medium distance) ----------

    @Test
    void motorcycleHasMediumDistanceLimits() {
        MotorcycleDriver driver = new MotorcycleDriver("m1", "Omar", start);

        assertEquals(10, driver.getMaxDistance(), DELTA);
        assertEquals(10, driver.getMaxItems());
        assertEquals(40, driver.getSpeedKmh(), DELTA);
    }

    @Test
    void motorcycleDeliversWithinItsLimits() {
        MotorcycleDriver driver = new MotorcycleDriver("m1", "Omar", start);

        assertTrue(driver.canDeliver(orderTo(new Location(3, 4), 2)));
    }

    @Test
    void motorcycleDeliversExactlyAtItsLimits() {
        MotorcycleDriver driver = new MotorcycleDriver("m1", "Omar", start);

        assertTrue(driver.canDeliver(orderTo(new Location(10, 0), 10)));
    }

    @Test
    void motorcycleCannotDeliverTooFar() {
        MotorcycleDriver driver = new MotorcycleDriver("m1", "Omar", start);

        assertFalse(driver.canDeliver(orderTo(new Location(11, 0), 2)));
    }

    @Test
    void motorcycleCannotCarryTooManyItems() {
        MotorcycleDriver driver = new MotorcycleDriver("m1", "Omar", start);

        assertFalse(driver.canDeliver(orderTo(new Location(3, 4), 11)));
    }

    // ---------- Electric vehicle driver (battery / range) ----------

    @Test
    void electricVehicleHasItsOwnLimits() {
        ElectricVehicleDriver driver = new ElectricVehicleDriver("e1", "Lina", start, 80);

        assertEquals(20, driver.getMaxDistance(), DELTA);
        assertEquals(15, driver.getMaxItems());
        assertEquals(45, driver.getSpeedKmh(), DELTA);
        assertEquals(80, driver.getBatteryPercent());
    }

    @Test
    void electricVehicleRangeDependsOnBattery() {
        assertEquals(20.0, new ElectricVehicleDriver("e1", "Lina", start, 50).getRange(), DELTA);
        assertEquals(40.0, new ElectricVehicleDriver("e1", "Lina", start, 100).getRange(), DELTA);
        assertEquals(0.0, new ElectricVehicleDriver("e1", "Lina", start, 0).getRange(), DELTA);
    }

    @Test
    void electricVehicleDeliversWhenBatteryIsEnough() {
        ElectricVehicleDriver driver = new ElectricVehicleDriver("e1", "Lina", start, 100);

        assertTrue(driver.canDeliver(orderTo(new Location(3, 4), 2)));
    }

    @Test
    void electricVehicleCannotDeliverWithInsufficientBattery() {
        // 10% battery = 4 km range, but the trip is 5 km
        ElectricVehicleDriver driver = new ElectricVehicleDriver("e1", "Lina", start, 10);

        assertFalse(driver.canDeliver(orderTo(new Location(3, 4), 2)));
    }

    @Test
    void electricVehicleCannotDeliverBeyondItsMaxDistance() {
        ElectricVehicleDriver driver = new ElectricVehicleDriver("e1", "Lina", start, 100);

        assertFalse(driver.canDeliver(orderTo(new Location(21, 0), 2)));
    }

    @Test
    void electricVehicleCannotCarryTooManyItems() {
        ElectricVehicleDriver driver = new ElectricVehicleDriver("e1", "Lina", start, 100);

        assertFalse(driver.canDeliver(orderTo(new Location(3, 4), 16)));
    }

    @Test
    void batteryMustBeBetweenZeroAndOneHundred() {
        assertThrows(IllegalArgumentException.class,
                () -> new ElectricVehicleDriver("e1", "Lina", start, -1));
        assertThrows(IllegalArgumentException.class,
                () -> new ElectricVehicleDriver("e1", "Lina", start, 101));
        assertEquals(0, new ElectricVehicleDriver("e1", "Lina", start, 0).getBatteryPercent());
        assertEquals(100, new ElectricVehicleDriver("e1", "Lina", start, 100).getBatteryPercent());
    }

    // ---------- Shared driver rules ----------

    @Test
    void newDriverIsAvailable() {
        MotorcycleDriver driver = new MotorcycleDriver("m1", "Omar", start);

        assertEquals(DriverStatus.AVAILABLE, driver.getStatus());
        assertTrue(driver.isAvailable());
    }

    @Test
    void busyDriverIsNotAvailable() {
        MotorcycleDriver driver = new MotorcycleDriver("m1", "Omar", start);
        driver.setStatus(DriverStatus.BUSY);

        assertFalse(driver.isAvailable());
    }

    @Test
    void nullStatusIsRejected() {
        MotorcycleDriver driver = new MotorcycleDriver("m1", "Omar", start);

        assertThrows(IllegalArgumentException.class, () -> driver.setStatus(null));
    }

    @Test
    void locationCanBeUpdated() {
        MotorcycleDriver driver = new MotorcycleDriver("m1", "Omar", start);
        Location newLocation = new Location(5, 5);
        driver.setLocation(newLocation);

        assertEquals(newLocation, driver.getLocation());
    }

    @Test
    void nullLocationIsRejected() {
        MotorcycleDriver driver = new MotorcycleDriver("m1", "Omar", start);

        assertThrows(IllegalArgumentException.class, () -> driver.setLocation(null));
    }

    @Test
    void driverDetailsAreRequired() {
        assertThrows(IllegalArgumentException.class, () -> new MotorcycleDriver(null, "Omar", start));
        assertThrows(IllegalArgumentException.class, () -> new MotorcycleDriver("  ", "Omar", start));
        assertThrows(IllegalArgumentException.class, () -> new MotorcycleDriver("m1", null, start));
        assertThrows(IllegalArgumentException.class, () -> new MotorcycleDriver("m1", " ", start));
        assertThrows(IllegalArgumentException.class, () -> new MotorcycleDriver("m1", "Omar", null));
    }

    @Test
    void driverKeepsItsIdAndName() {
        MotorcycleDriver driver = new MotorcycleDriver("m1", "Omar", start);

        assertEquals("m1", driver.getId());
        assertEquals("Omar", driver.getName());
    }
}