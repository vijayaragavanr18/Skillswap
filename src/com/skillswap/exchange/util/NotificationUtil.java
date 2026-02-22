package com.skillswap.exchange.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;

/**
 * Utility class for sending notifications to users.
 */
public class NotificationUtil {

    private NotificationUtil() {}

    /**
     * Saves a notification to the database and prints it.
     */
    public static void sendNotification(int userId, String type, String title, String message) {
        String sql = "INSERT INTO notifications (user_id, notification_type, title, message, created_timestamp) VALUES (?, ?, ?, ?, ?)";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                pstmt.setString(2, type);
                pstmt.setString(3, title);
                pstmt.setString(4, message);
                pstmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
                pstmt.executeUpdate();
            }
        } catch (Exception e) {
            LoggerUtil.warn("Failed to save notification to DB: " + e.getMessage());
        }

        LoggerUtil.info("[Notification -> User " + userId + "] " + title + ": " + message);
    }

    /**
     * Sends a session reminder notification.
     */
    public static void sendSessionReminder(int userId, int sessionId, String message) {
        sendNotification(userId, "SESSION_REMINDER", "Session Reminder", message + " (Session #" + sessionId + ")");
    }

    /**
     * Sends a booking confirmation notification.
     */
    public static void sendBookingConfirmation(int userId, int bookingId) {
        sendNotification(userId, "BOOKING_CONFIRMED", "Booking Confirmed", "Your booking #" + bookingId + " has been confirmed.");
    }
}
