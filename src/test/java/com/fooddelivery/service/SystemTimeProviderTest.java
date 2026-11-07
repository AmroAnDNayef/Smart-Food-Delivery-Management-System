package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class SystemTimeProviderTest {
    @Test
    void nowReturnsCurrentTime() {
        assertNotNull(new SystemTimeProvider().now());
    }
}