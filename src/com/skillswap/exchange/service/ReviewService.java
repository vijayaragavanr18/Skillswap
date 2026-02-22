package com.skillswap.exchange.service;

import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewService {

    public ReviewService() {}

    public void addReview(int sessionId, int reviewerId, int reviewedUserId, double rating, String feedback) {
        String insertSql = "INSERT INTO reviews (session_id, reviewer_id, reviewed_user_id, rating, feedback, created_at) " +
                           "VALUES (?, ?, ?, ?, ?, NOW())";
        String updateAnalyticsSql = "UPDATE user_analytics SET avg_rating = " +
                                    "(SELECT COALESCE(AVG(rating), 0) FROM reviews WHERE reviewed_user_id = ?), " +
                                    "updated_at = NOW() WHERE user_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    insertPs.setInt(1, sessionId);
                    insertPs.setInt(2, reviewerId);
                    insertPs.setInt(3, reviewedUserId);
                    insertPs.setDouble(4, rating);
                    insertPs.setString(5, feedback);
                    insertPs.executeUpdate();
                }
                try (PreparedStatement updatePs = conn.prepareStatement(updateAnalyticsSql)) {
                    updatePs.setInt(1, reviewedUserId);
                    updatePs.setInt(2, reviewedUserId);
                    updatePs.executeUpdate();
                }
                conn.commit();
                LoggerUtil.logInfo("Review added for session " + sessionId +
                    " by reviewer " + reviewerId + " for user " + reviewedUserId + " rating=" + rating);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            LoggerUtil.logError("Error adding review for session " + sessionId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<String[]> getReviewsForUser(int userId) {
        List<String[]> reviews = new ArrayList<>();
        String sql = "SELECT r.id, r.session_id, " +
                     "u.first_name || ' ' || u.last_name AS reviewer_name, " +
                     "r.rating, r.feedback, r.created_at " +
                     "FROM reviews r " +
                     "JOIN users u ON r.reviewer_id = u.id " +
                     "WHERE r.reviewed_user_id = ? " +
                     "ORDER BY r.created_at DESC";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        String.valueOf(rs.getInt("session_id")),
                        rs.getString("reviewer_name"),
                        String.valueOf(rs.getDouble("rating")),
                        rs.getString("feedback"),
                        rs.getString("created_at")
                    });
                }
            }
            LoggerUtil.logInfo("Retrieved " + reviews.size() + " reviews for user " + userId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting reviews for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return reviews;
    }

    public List<String[]> getReviewsByUser(int userId) {
        List<String[]> reviews = new ArrayList<>();
        String sql = "SELECT r.id, r.session_id, " +
                     "u.first_name || ' ' || u.last_name AS reviewed_name, " +
                     "r.rating, r.feedback, r.created_at " +
                     "FROM reviews r " +
                     "JOIN users u ON r.reviewed_user_id = u.id " +
                     "WHERE r.reviewer_id = ? " +
                     "ORDER BY r.created_at DESC";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        String.valueOf(rs.getInt("session_id")),
                        rs.getString("reviewed_name"),
                        String.valueOf(rs.getDouble("rating")),
                        rs.getString("feedback"),
                        rs.getString("created_at")
                    });
                }
            }
            LoggerUtil.logInfo("Retrieved " + reviews.size() + " reviews by user " + userId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting reviews by user " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return reviews;
    }

    public double getAverageRating(int userId) {
        String sql = "SELECT COALESCE(AVG(rating), 0) AS avg_rating FROM reviews WHERE reviewed_user_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("avg_rating");
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting average rating for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return 0.0;
    }

    public void addEndorsement(int endorserId, int endorsedUserId, int skillId, String comments) {
        String sql = "INSERT INTO endorsements (endorser_id, endorsed_user_id, skill_id, comments, created_at) " +
                     "VALUES (?, ?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, endorserId);
            ps.setInt(2, endorsedUserId);
            ps.setInt(3, skillId);
            ps.setString(4, comments);
            ps.executeUpdate();
            LoggerUtil.logInfo("Endorsement added: endorser=" + endorserId +
                " endorsed=" + endorsedUserId + " skill=" + skillId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error adding endorsement: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
