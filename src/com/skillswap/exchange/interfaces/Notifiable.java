package com.skillswap.exchange.interfaces;

/**
 * Defines the contract for entities that can receive notifications.
 */
public interface Notifiable {
    void sendNotification(String title, String message);
    void markNotificationRead(int notificationId);
    int getUnreadNotificationCount();
}
