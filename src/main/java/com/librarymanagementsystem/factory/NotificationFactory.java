package com.librarymanagementsystem.factory;

import com.librarymanagementsystem.enums.NotificationType;
import com.librarymanagementsystem.notification.ConsoleNotificationChannel;
import com.librarymanagementsystem.notification.LoggingNotificationChannel;
import com.librarymanagementsystem.notification.NotificationChannel;

public class NotificationFactory {

    private NotificationFactory() {
    }

    public static NotificationChannel createNotification(NotificationType type) {
        switch (type) {
            case CONSOLE:
                return new ConsoleNotificationChannel();
            case LOGGING:
                return new LoggingNotificationChannel();
            default:
                throw new IllegalArgumentException("Invalid notification type: " + type);
        }
    }
}
