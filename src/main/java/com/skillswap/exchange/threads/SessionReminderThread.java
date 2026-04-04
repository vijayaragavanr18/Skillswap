package com.skillswap.exchange.threads;

import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import com.skillswap.exchange.util.NotificationUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Thread that checks for upcoming sessions and sends reminders.
 * Extends Thread class (as required by spec).
 * Runs every 5 minutes as a daemon thread.
 * Sends reminders at 24 hours, 1 hour, and 15 minutes before session.
 */
public class SessionReminderThread extends Thread {
    private volatile boolean running = true;
    private static final long CHECK_INTERVAL_MS = 5 * 60 * 1000; // 5 minutes

    public SessionReminderThread() {
        super("SessionReminderThread");
        setDaemon(true);
    }

    @Override
    public void run() {
        LoggerUtil.info("🔔 SessionReminderThread started (checking every 5 minutes)");
        while (running) {
            try {
                checkAndSendReminders();
                Thread.sleep(CHECK_INTERVAL_MS);
            } catch (InterruptedException e) {
                LoggerUtil.info("SessionReminderThread interrupted, shutting down...");
                running = false;
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                LoggerUtil.error("Error in SessionReminderThread", e);
                try { Thread.sleep(30000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
    }

    private void checkAndSendReminders() {
        String sql = "SELECT b.booking_id, b.seeker_id, b.provider_id, b.booking_date, b.start_time, " +
                     "so.title as offering_title " +
                     "FROM bookings b " +
                     "JOIN skill_offerings so ON b.offering_id = so.offering_id " +
                     "WHERE b.status = 'CONFIRMED' " +
                     "AND (b.booking_date + b.start_time) > NOW() " +
                     "AND (b.booking_date + b.start_time) < NOW() + INTERVAL '25 hours'";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    int bookingId = rs.getInt("booking_id");
                    int seekerId = rs.getInt("seeker_id");
                    int providerId = rs.getInt("provider_id");
                    Date bookingDate = rs.getDate("booking_date");
                    Time startTime = rs.getTime("start_time");
                    String title = rs.getString("offering_title");

                    LocalDateTime sessionDateTime = LocalDateTime.of(
                        bookingDate.toLocalDate(), startTime.toLocalTime()
                    );
                    long minutesUntil = ChronoUnit.MINUTES.between(LocalDateTime.now(), sessionDateTime);

                    String message = null;

                    if (minutesUntil <= 15 && minutesUntil > 0) {
                        message = "⏰ Session '" + title + "' starts in " + minutesUntil + " minutes!";
                    } else if (minutesUntil <= 60 && minutesUntil > 15) {
                        message = "🔔 Session '" + title + "' starts in about 1 hour!";
                    } else if (minutesUntil <= 1440 && minutesUntil > 1380) {
                        message = "📅 Reminder: Session '" + title + "' is tomorrow!";
                    }

                    if (message != null) {
                        // Send to both seeker and provider
                        try {
                            NotificationUtil.sendSessionReminder(seekerId, bookingId, message);
                            NotificationUtil.sendSessionReminder(providerId, bookingId, message);
                        } catch (Exception e) {
                            LoggerUtil.error("Failed to send reminder for booking " + bookingId, e);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to check session reminders", e);
        }
    }

    public void stopThread() {
        running = false;
        this.interrupt();
    }
}
