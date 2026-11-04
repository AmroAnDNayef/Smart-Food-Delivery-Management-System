package com.fooddelivery.notification;

/** Sends a notification message. Mocked in tests. */
public interface NotificationService {
    void send(String message);
}