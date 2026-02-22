package com.skillswap.exchange.threads;

import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.*;

/**
 * Runnable that generates and updates analytics periodically.
 * Implements Runnable interface.
 * Runs every 6 hours to aggregate analytics data.
 */
public class AnalyticsGeneratorThread implements Runnable {
    private volatile boolean running = true;
    private static final long CHECK_INTERVAL_MS = 6 * 60 * 60 * 1000; // 6 hours

    @Override
    public void run() {
        LoggerUtil.info("📊 AnalyticsGeneratorThread started (generating every 6 hours)");
        while (running) {
            try {
                generateAnalytics();
                Thread.sleep(CHECK_INTERVAL_MS);
            } catch (InterruptedException e) {
                LoggerUtil.info("AnalyticsGeneratorThread interrupted, shutting down...");
                running = false;
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                LoggerUtil.error("Error in AnalyticsGeneratorThread", e);
                try { Thread.sleep(60000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
    }

    private void generateAnalytics() {
        LoggerUtil.info("📊 Generating analytics reports...");

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            updateUserAnalytics(conn);
            updateSkillAnalytics(conn);
            LoggerUtil.info("📊 Analytics generation complete");
        } catch (SQLException e) {
            LoggerUtil.error("Failed to generate analytics", e);
        }
    }

    private void updateUserAnalytics(Connection conn) throws SQLException {
        // Update sessions_completed and sessions_cancelled for all users
        String sql = "UPDATE user_analytics ua SET " +
                     "sessions_completed = COALESCE((SELECT COUNT(*) FROM sessions s " +
                     "  JOIN bookings b ON s.booking_id = b.booking_id " +
                     "  WHERE (b.provider_id = ua.user_id OR b.seeker_id = ua.user_id) " +
                     "  AND s.status = 'COMPLETED'), 0), " +
                     "sessions_cancelled = COALESCE((SELECT COUNT(*) FROM sessions s " +
                     "  JOIN bookings b ON s.booking_id = b.booking_id " +
                     "  WHERE (b.provider_id = ua.user_id OR b.seeker_id = ua.user_id) " +
                     "  AND s.status = 'CANCELLED'), 0), " +
                     "total_hours_exchanged = COALESCE((SELECT SUM(s.duration_minutes) / 60.0 FROM sessions s " +
                     "  JOIN bookings b ON s.booking_id = b.booking_id " +
                     "  WHERE (b.provider_id = ua.user_id OR b.seeker_id = ua.user_id) " +
                     "  AND s.status = 'COMPLETED'), 0), " +
                     "avg_rating = COALESCE((SELECT AVG(r.rating) FROM reviews r " +
                     "  WHERE r.reviewed_user_id = ua.user_id), 0), " +
                     "total_earned = COALESCE((SELECT tw.total_earned FROM time_wallets tw " +
                     "  WHERE tw.user_id = ua.user_id), 0), " +
                     "total_spent = COALESCE((SELECT tw.total_spent FROM time_wallets tw " +
                     "  WHERE tw.user_id = ua.user_id), 0)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int rows = pstmt.executeUpdate();
            LoggerUtil.info("Updated user analytics for " + rows + " users");
        }
    }

    private void updateSkillAnalytics(Connection conn) throws SQLException {
        // Update skill analytics - total sessions, avg rating, active providers
        String sql = "INSERT INTO skill_analytics (skill_id, total_sessions, avg_rating, active_providers) " +
                     "SELECT s.skill_id, " +
                     "  COALESCE((SELECT COUNT(*) FROM sessions sess " +
                     "    JOIN bookings b ON sess.booking_id = b.booking_id " +
                     "    JOIN skill_offerings so2 ON b.offering_id = so2.offering_id " +
                     "    WHERE so2.skill_id = s.skill_id AND sess.status = 'COMPLETED'), 0), " +
                     "  COALESCE((SELECT AVG(r.rating) FROM reviews r " +
                     "    JOIN sessions sess ON r.session_id = sess.session_id " +
                     "    JOIN bookings b ON sess.booking_id = b.booking_id " +
                     "    JOIN skill_offerings so2 ON b.offering_id = so2.offering_id " +
                     "    WHERE so2.skill_id = s.skill_id), 0), " +
                     "  (SELECT COUNT(DISTINCT so3.provider_id) FROM skill_offerings so3 " +
                     "    WHERE so3.skill_id = s.skill_id AND so3.is_active = true) " +
                     "FROM skills s " +
                     "ON CONFLICT (skill_id) DO UPDATE SET " +
                     "  total_sessions = EXCLUDED.total_sessions, " +
                     "  avg_rating = EXCLUDED.avg_rating, " +
                     "  active_providers = EXCLUDED.active_providers, " +
                     "  last_updated = NOW()";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int rows = pstmt.executeUpdate();
            LoggerUtil.info("Updated skill analytics for " + rows + " skills");
        }
    }

    public void stop() {
        running = false;
    }
}
