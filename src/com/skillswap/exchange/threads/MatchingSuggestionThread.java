package com.skillswap.exchange.threads;

import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import com.skillswap.exchange.util.NotificationUtil;

import java.sql.*;

/**
 * Runnable that periodically suggests skill matches for open requests.
 * Implements Runnable interface.
 * Runs every 30 minutes.
 */
public class MatchingSuggestionThread implements Runnable {
    private volatile boolean running = true;
    private static final long CHECK_INTERVAL_MS = 30 * 60 * 1000; // 30 minutes

    @Override
    public void run() {
        LoggerUtil.info("🔍 MatchingSuggestionThread started (checking every 30 minutes)");
        while (running) {
            try {
                suggestMatches();
                Thread.sleep(CHECK_INTERVAL_MS);
            } catch (InterruptedException e) {
                LoggerUtil.info("MatchingSuggestionThread interrupted, shutting down...");
                running = false;
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                LoggerUtil.error("Error in MatchingSuggestionThread", e);
                try { Thread.sleep(60000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
    }

    private void suggestMatches() {
        // Find open requests that have matching providers
        String sql = "SELECT sr.request_id, sr.seeker_id, sr.skill_id, s.skill_name, " +
                     "COUNT(so.offering_id) as available_providers " +
                     "FROM service_requests sr " +
                     "JOIN skills s ON sr.skill_id = s.skill_id " +
                     "LEFT JOIN skill_offerings so ON sr.skill_id = so.skill_id AND so.is_active = true " +
                     "AND so.provider_id != sr.seeker_id " +
                     "WHERE sr.status = 'OPEN' " +
                     "GROUP BY sr.request_id, sr.seeker_id, sr.skill_id, s.skill_name " +
                     "HAVING COUNT(so.offering_id) > 0";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {

                int suggestions = 0;
                while (rs.next()) {
                    int requestId = rs.getInt("request_id");
                    int seekerId = rs.getInt("seeker_id");
                    String skillName = rs.getString("skill_name");
                    int availableProviders = rs.getInt("available_providers");

                    // Check if we already notified about this request recently
                    if (!hasRecentNotification(conn, seekerId, requestId)) {
                        String message = "🔍 Found " + availableProviders + " provider(s) for your '" +
                                         skillName + "' request! Check your matches.";
                        try {
                            NotificationUtil.sendNotification(seekerId, "MATCH_SUGGESTION", "New Match Found", message);
                            suggestions++;
                        } catch (Exception e) {
                            LoggerUtil.error("Failed to send match suggestion", e);
                        }
                    }
                }

                if (suggestions > 0) {
                    LoggerUtil.info("🔍 Sent " + suggestions + " match suggestions");
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to run matching suggestions", e);
        }
    }

    private boolean hasRecentNotification(Connection conn, int userId, int requestId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? " +
                     "AND notification_type = 'MATCH_SUGGESTION' " +
                     "AND message LIKE '%request%' " +
                     "AND created_at > NOW() - INTERVAL '30 minutes'";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            // Ignore - just send the notification
        }
        return false;
    }

    public void stop() {
        running = false;
    }
}
