package com.skillswap.exchange.service;

import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewService {

    public ReviewService() {}

    public void addReview(int sessionId, int reviewerId, int revieweeId, double rating, String reviewText) {
        String insertSql = "INSERT INTO reviews (session_id, reviewer_id, reviewee_id, rating, review_text, review_date) " +
                           "VALUES (?, ?, ?, ?, ?, NOW())";
        String updateAnalyticsSql = "UPDATE user_analytics SET avg_rating_received = " +
                                    "(SELECT COALESCE(AVG(rating), 0) FROM reviews WHERE reviewee_id = ?), " +
                                    "last_updated = NOW() WHERE user_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    insertPs.setInt(1, sessionId);
                    insertPs.setInt(2, reviewerId);
                    insertPs.setInt(3, revieweeId);
                    insertPs.setDouble(4, rating);
                    insertPs.setString(5, reviewText);
                    insertPs.executeUpdate();
                }
                try (PreparedStatement updatePs = conn.prepareStatement(updateAnalyticsSql)) {
                    updatePs.setInt(1, revieweeId);
                    updatePs.setInt(2, revieweeId);
                    updatePs.executeUpdate();
                }
                conn.commit();
                LoggerUtil.logInfo("Review added for session " + sessionId +
                    " by reviewer " + reviewerId + " for user " + revieweeId + " rating=" + rating);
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
        String sql = "SELECT r.review_id, r.session_id, " +
                     "u.full_name AS reviewer_name, " +
                     "r.rating, r.review_text, r.review_date " +
                     "FROM reviews r " +
                     "JOIN users u ON r.reviewer_id = u.user_id " +
                     "WHERE r.reviewee_id = ? " +
                     "ORDER BY r.review_date DESC";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(new String[]{
                        String.valueOf(rs.getInt("review_id")),
                        String.valueOf(rs.getInt("session_id")),
                        rs.getString("reviewer_name"),
                        String.valueOf(rs.getDouble("rating")),
                        rs.getString("review_text"),
                        rs.getString("review_date")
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
        String sql = "SELECT r.review_id, r.session_id, " +
                     "u.full_name AS reviewed_name, " +
                     "r.rating, r.review_text, r.review_date " +
                     "FROM reviews r " +
                     "JOIN users u ON r.reviewee_id = u.user_id " +
                     "WHERE r.reviewer_id = ? " +
                     "ORDER BY r.review_date DESC";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(new String[]{
                        String.valueOf(rs.getInt("review_id")),
                        String.valueOf(rs.getInt("session_id")),
                        rs.getString("reviewed_name"),
                        String.valueOf(rs.getDouble("rating")),
                        rs.getString("review_text"),
                        rs.getString("review_date")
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
        String sql = "SELECT COALESCE(AVG(rating), 0) AS avg_rating FROM reviews WHERE reviewee_id = ?";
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

    public void addEndorsement(int endorserId, int userSkillId, String comments) {
        String sql = "INSERT INTO endorsements (endorser_id, user_skill_id, comment, endorsement_date) " +
                     "VALUES (?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, endorserId);
            ps.setInt(2, userSkillId);
            ps.setString(3, comments);
            ps.executeUpdate();
            LoggerUtil.logInfo("Endorsement added: endorser=" + endorserId +
                " user_skill=" + userSkillId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error adding endorsement: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
