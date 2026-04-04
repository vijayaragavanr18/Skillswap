package com.skillswap.exchange.threads;

import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import com.skillswap.exchange.util.TrustScoreCalculator;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Runnable that recalculates trust scores for all users periodically.
 * Implements Runnable interface.
 * Runs every 24 hours (daily recalculation).
 */
public class TrustScoreUpdaterThread implements Runnable {
    private volatile boolean running = true;
    private static final long CHECK_INTERVAL_MS = 24 * 60 * 60 * 1000; // 24 hours

    @Override
    public void run() {
        LoggerUtil.info("⭐ TrustScoreUpdaterThread started (recalculating daily)");
        while (running) {
            try {
                recalculateAllTrustScores();
                Thread.sleep(CHECK_INTERVAL_MS);
            } catch (InterruptedException e) {
                LoggerUtil.info("TrustScoreUpdaterThread interrupted, shutting down...");
                running = false;
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                LoggerUtil.error("Error in TrustScoreUpdaterThread", e);
                try { Thread.sleep(60000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
    }

    private void recalculateAllTrustScores() {
        LoggerUtil.info("Recalculating trust scores for all users...");
        List<Integer> userIds = new ArrayList<>();

        // Get all active user IDs
        String userSql = "SELECT user_id FROM users WHERE is_active = true";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(userSql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    userIds.add(rs.getInt("user_id"));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to fetch user IDs for trust score update", e);
            return;
        }

        int updated = 0;
        for (int userId : userIds) {
            try {
                updateTrustScoreForUser(userId);
                updated++;
            } catch (Exception e) {
                LoggerUtil.error("Failed to update trust score for user " + userId, e);
            }
        }
        LoggerUtil.info("⭐ Trust scores recalculated for " + updated + "/" + userIds.size() + " users");
    }

    private void updateTrustScoreForUser(int userId) throws SQLException {
        Connection conn = DBConnection.getInstance().getConnection();

        // Gather metrics
        int sessionsCompleted = 0, sessionsCancelled = 0;
        double avgRating = 0;
        int endorsementCount = 0;
        int monthsActive = 0;
        int disputeCount = 0;

        // Sessions
        String sessionSql = "SELECT sessions_completed, sessions_cancelled FROM user_analytics WHERE user_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sessionSql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                sessionsCompleted = rs.getInt("sessions_completed");
                sessionsCancelled = rs.getInt("sessions_cancelled");
            }
        }

        // Average rating
        String ratingSql = "SELECT AVG(rating) as avg_rating FROM reviews WHERE reviewed_user_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(ratingSql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next() && rs.getObject("avg_rating") != null) {
                avgRating = rs.getDouble("avg_rating");
            }
        }

        // Endorsements
        String endorseSql = "SELECT COUNT(*) as cnt FROM endorsements WHERE endorsed_user_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(endorseSql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                endorsementCount = rs.getInt("cnt");
            }
        }

        // Months active
        String activeSql = "SELECT EXTRACT(MONTH FROM AGE(NOW(), created_at))::int as months FROM users WHERE user_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(activeSql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                monthsActive = rs.getInt("months");
            }
        }

        // Disputes
        String disputeSql = "SELECT COUNT(*) as cnt FROM disputes WHERE raised_against_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(disputeSql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                disputeCount = rs.getInt("cnt");
            }
        }

        // Calculate score
        int totalSessions = sessionsCompleted + sessionsCancelled;
        double completionRate = totalSessions > 0 ? (double) sessionsCompleted / totalSessions : 1.0;

        double score = TrustScoreCalculator.calculateTrustScore(
            completionRate, avgRating, endorsementCount, monthsActive, disputeCount
        );

        // Update trust_scores table
        String updateSql = "INSERT INTO trust_scores (user_id, overall_score, completion_rate, response_rate, endorsement_count) " +
                           "VALUES (?, ?, ?, 100, ?) " +
                           "ON CONFLICT (user_id) DO UPDATE SET " +
                           "overall_score = EXCLUDED.overall_score, completion_rate = EXCLUDED.completion_rate, " +
                           "endorsement_count = EXCLUDED.endorsement_count, last_calculated = NOW()";
        try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
            pstmt.setInt(1, userId);
            pstmt.setDouble(2, score);
            pstmt.setDouble(3, completionRate * 100);
            pstmt.setInt(4, endorsementCount);
            pstmt.executeUpdate();
        }
    }

    public void stop() {
        running = false;
    }
}
