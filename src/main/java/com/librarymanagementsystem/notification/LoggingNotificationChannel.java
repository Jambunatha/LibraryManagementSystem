package com.librarymanagementsystem.notification;

public class LoggingNotificationChannel implements NotificationChannel {
    @Override
    public void notifyPatron(String patronId, String message) {
        System.out.println("Logging notification for Patron ID: " + patronId + " : Message: " + message);
    }
}
