package com.fooddelivery.notification;

import org.junit.jupiter.api.Test;

class ConsoleNotificationServiceTest {
    @Test
    void sendDoesNotThrow() {
        new ConsoleNotificationService().send("Hello");
    }
}