package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class SystemTimeProviderTest {

    @Test
    void nowReturnsTheCurrentTime() {
        LocalDateTime before = LocalDateTime.now();
        LocalDateTime result = new SystemTimeProvider().now();
        LocalDateTime after = LocalDateTime.now();

        assertFalse(result.isBefore(before));
        assertFalse(result.isAfter(after));
    }
}