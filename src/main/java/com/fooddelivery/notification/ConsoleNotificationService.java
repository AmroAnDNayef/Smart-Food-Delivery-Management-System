package com.fooddelivery.notification;

/** Simple implementation that prints notifications to the console. */
public class ConsoleNotificationService implements NotificationService {
    @Override
    public void send(String message) {
        System.out.println("[Notification] " + message);
    }
}