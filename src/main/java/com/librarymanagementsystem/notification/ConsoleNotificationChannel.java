package com.librarymanagementsystem.notification;

public class ConsoleNotificationChannel implements NotificationChannel {
    @Override
    public void notifyPatron(String patronId, String message) {
        System.out.println("Notification to Patron ID: " + patronId + " - " + message);
    }
}
