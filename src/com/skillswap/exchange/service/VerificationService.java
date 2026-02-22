package com.skillswap.exchange.service;

import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VerificationService {

    public VerificationService() {}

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
            LoggerUtil.logInfo("Endorsement added: endorser=" + endorserId + " endorsed=" + endorsedUserId + " skill=" + skillId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error adding endorsement: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<String[]> getUserEndorsements(int userId) {
        List<String[]> endorsements = new ArrayList<>();
        String sql = "SELECT e.id, u.first_name || ' ' || u.last_name AS endorser_name, " +
                     "s.name AS skill_name, e.comments, e.created_at " +
                     "FROM endorsements e " +
                     "JOIN users u ON e.endorser_id = u.id " +
                     "JOIN skills s ON e.skill_id = s.id " +
                     "WHERE e.endorsed_user_id = ? " +
                     "ORDER BY e.created_at DESC";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    endorsements.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("endorser_name"),
                        rs.getString("skill_name"),
                        rs.getString("comments"),
                        rs.getString("created_at")
                    });
                }
            }
            LoggerUtil.logInfo("Retrieved " + endorsements.size() + " endorsements for user " + userId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting endorsements for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return endorsements;
    }

    public void awardBadge(int userId, int badgeId) {
        String sql = "INSERT INTO user_badges (user_id, badge_id, awarded_at) " +
                     "VALUES (?, ?, NOW()) ON CONFLICT DO NOTHING";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, badgeId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                LoggerUtil.logInfo("Badge " + badgeId + " awarded to user " + userId);
            } else {
                LoggerUtil.logInfo("Badge " + badgeId + " already exists for user " + userId);
            }
        } catch (SQLException e) {
            LoggerUtil.logError("Error awarding badge: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<String[]> getUserBadges(int userId) {
        List<String[]> badges = new ArrayList<>();
        String sql = "SELECT ub.id, b.name, b.description, b.icon, ub.awarded_at " +
                     "FROM user_badges ub " +
                     "JOIN badges b ON ub.badge_id = b.id " +
                     "WHERE ub.user_id = ? " +
                     "ORDER BY ub.awarded_at DESC";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    badges.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("icon"),
                        rs.getString("awarded_at")
                    });
                }
            }
            LoggerUtil.logInfo("Retrieved " + badges.size() + " badges for user " + userId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting badges for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return badges;
    }

    public void updateTrustScore(int userId) {
        String sql = "SELECT " +
                     "(SELECT COUNT(*) FILTER (WHERE status = 'COMPLETED') FROM sessions WHERE provider_id = ? OR requester_id = ?) AS completed, " +
                     "(SELECT COUNT(*) FROM sessions WHERE provider_id = ? OR requester_id = ?) AS total_sessions, " +
                     "(SELECT COALESCE(AVG(rating), 0) FROM reviews WHERE reviewed_user_id = ?) AS avg_rating, " +
                     "(SELECT COUNT(*) FROM endorsements WHERE endorsed_user_id = ?) AS endorsement_count, " +
                     "(SELECT EXTRACT(MONTH FROM AGE(NOW(), created_at)) FROM users WHERE id = ?) AS months_active, " +
                     "(SELECT COUNT(*) FROM disputes WHERE raised_by_id = ? OR raised_against_id = ?) AS dispute_count";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            ps.setInt(4, userId);
            ps.setInt(5, userId);
            ps.setInt(6, userId);
            ps.setInt(7, userId);
            ps.setInt(8, userId);
            ps.setInt(9, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int completed = rs.getInt("completed");
                    int totalSessions = rs.getInt("total_sessions");
                    double avgRating = rs.getDouble("avg_rating");
                    int endorsementCount = rs.getInt("endorsement_count");
                    double monthsActive = rs.getDouble("months_active");
                    int disputeCount = rs.getInt("dispute_count");

                    double completionRate = totalSessions > 0 ? (double) completed / totalSessions : 0;
                    double endorsementFactor = Math.min((double) endorsementCount / 10, 1.0);
                    double monthsFactor = Math.min(monthsActive / 12, 1.0);
                    double disputeFactor = totalSessions > 0 ? Math.min((double) disputeCount / totalSessions, 1.0) : 0;

                    double trustScore = 50
                            + 20 * completionRate
                            + 15 * (avgRating / 5)
                            + 10 * endorsementFactor
                            + 5 * monthsFactor
                            - 10 * disputeFactor;

                    String upsert = "INSERT INTO trust_scores (user_id, score, updated_at) " +
                                    "VALUES (?, ?, NOW()) " +
                                    "ON CONFLICT (user_id) DO UPDATE SET score = ?, updated_at = NOW()";
                    try (PreparedStatement upsertPs = conn.prepareStatement(upsert)) {
                        upsertPs.setInt(1, userId);
                        upsertPs.setDouble(2, trustScore);
                        upsertPs.setDouble(3, trustScore);
                        upsertPs.executeUpdate();
                    }
                    LoggerUtil.logInfo("Trust score updated for user " + userId + ": " + trustScore);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logError("Error updating trust score for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public double getTrustScore(int userId) {
        String sql = "SELECT score FROM trust_scores WHERE user_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("score");
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting trust score for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return 0.0;
    }
}
