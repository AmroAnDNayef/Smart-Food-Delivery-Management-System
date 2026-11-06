package com.fooddelivery.notification;

public class ConsoleNotificationService implements NotificationService {
    @Override
    public void send(String message) {
        System.out.println("[Notification] " + message);
    }
}