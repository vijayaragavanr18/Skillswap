package com.skillswap.exchange.service;

import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnalyticsService {

    public AnalyticsService() {}

    public String[] getUserAnalytics(int userId) {
        String sql = "SELECT sessions_conducted, sessions_attended, total_credits_earned, total_credits_spent, " +
                     "avg_rating_received " +
                     "FROM user_analytics WHERE user_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                        String.valueOf(rs.getInt("sessions_conducted")),
                        String.valueOf(rs.getInt("sessions_attended")),
                        "0", // total_hours placeholder
                        String.valueOf(rs.getDouble("avg_rating_received")),
                        "0", // skills_taught placeholder
                        "0", // skills_learned placeholder
                        String.valueOf(rs.getDouble("total_credits_earned")),
                        String.valueOf(rs.getDouble("total_credits_spent"))
                    };
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting user analytics for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public void updateUserAnalytics(int userId) {
        String sql = "SELECT " +
                     "(SELECT COUNT(*) FROM sessions WHERE provider_id = ? AND status = 'COMPLETED') AS sessions_conducted, " +
                     "(SELECT COUNT(*) FROM sessions WHERE receiver_id = ? AND status = 'COMPLETED') AS sessions_attended, " +
                     "(SELECT COALESCE(AVG(rating), 0) FROM reviews WHERE reviewee_id = ?) AS avg_rating, " +
                     "(SELECT COALESCE(SUM(amount), 0) FROM transactions t JOIN time_wallets w ON t.wallet_id = w.wallet_id WHERE w.user_id = ? AND t.transaction_type = 'EARNING') AS total_earned, " +
                     "(SELECT COALESCE(SUM(amount), 0) FROM transactions t JOIN time_wallets w ON t.wallet_id = w.wallet_id WHERE w.user_id = ? AND t.transaction_type = 'SPENDING') AS total_spent";

        String upsert = "INSERT INTO user_analytics (user_id, sessions_conducted, sessions_attended, " +
                        "avg_rating_received, total_credits_earned, total_credits_spent, last_updated) " +
                        "VALUES (?, ?, ?, ?, ?, ?, NOW()) " +
                        "ON CONFLICT (user_id) DO UPDATE SET " +
                        "sessions_conducted = ?, sessions_attended = ?, avg_rating_received = ?, " +
                        "total_credits_earned = ?, total_credits_spent = ?, last_updated = NOW()";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            ps.setInt(4, userId);
            ps.setInt(5, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int sessionsConducted = rs.getInt("sessions_conducted");
                    int sessionsAttended = rs.getInt("sessions_attended");
                    double avgRating = rs.getDouble("avg_rating");
                    double totalEarned = rs.getDouble("total_earned");
                    double totalSpent = rs.getDouble("total_spent");

                    try (PreparedStatement upsertPs = conn.prepareStatement(upsert)) {
                        upsertPs.setInt(1, userId);
                        upsertPs.setInt(2, sessionsConducted);
                        upsertPs.setInt(3, sessionsAttended);
                        upsertPs.setDouble(4, avgRating);
                        upsertPs.setDouble(5, totalEarned);
                        upsertPs.setDouble(6, totalSpent);
                        upsertPs.setInt(7, sessionsConducted);
                        upsertPs.setInt(8, sessionsAttended);
                        upsertPs.setDouble(9, avgRating);
                        upsertPs.setDouble(10, totalEarned);
                        upsertPs.setDouble(11, totalSpent);
                        upsertPs.executeUpdate();
                    }
                    LoggerUtil.logInfo("User analytics updated for user " + userId);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logError("Error updating user analytics for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public String[] getSkillAnalytics(int skillId) {
        String sql = "SELECT total_sessions_offered, avg_rating " +
                     "FROM skill_analytics WHERE skill_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, skillId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                        String.valueOf(rs.getInt("total_sessions_offered")),
                        String.valueOf(rs.getDouble("avg_rating")),
                        "0" // active_providers placeholder
                    };
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting skill analytics for skill " + skillId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public void updateSkillAnalytics(int skillId) {
        String sql = "SELECT " +
                     "(SELECT COUNT(*) FROM sessions s WHERE s.skill_id = ? AND s.status = 'COMPLETED') AS total_sessions, " +
                     "(SELECT COALESCE(AVG(r.rating), 0) FROM reviews r JOIN sessions s ON r.session_id = s.session_id WHERE s.skill_id = ?) AS avg_rating";

        String upsert = "INSERT INTO skill_analytics (skill_id, total_sessions_offered, avg_rating, last_updated) " +
                        "VALUES (?, ?, ?, NOW()) " +
                        "ON CONFLICT (skill_id) DO UPDATE SET " +
                        "total_sessions_offered = ?, avg_rating = ?, last_updated = NOW()";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, skillId);
            ps.setInt(2, skillId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int totalSessions = rs.getInt("total_sessions");
                    double avgRating = rs.getDouble("avg_rating");

                    try (PreparedStatement upsertPs = conn.prepareStatement(upsert)) {
                        upsertPs.setInt(1, skillId);
                        upsertPs.setInt(2, totalSessions);
                        upsertPs.setDouble(3, avgRating);
                        upsertPs.setInt(4, totalSessions);
                        upsertPs.setDouble(5, avgRating);
                        upsertPs.executeUpdate();
                    }
                    LoggerUtil.logInfo("Skill analytics updated for skill " + skillId);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logError("Error updating skill analytics for skill " + skillId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<String[]> getLeaderboard(int limit) {
        List<String[]> leaderboard = new ArrayList<>();
        String sql = "SELECT u.user_id, u.full_name AS user_name, " +
                     "ua.avg_rating_received, ua.sessions_conducted " +
                     "FROM user_analytics ua " +
                     "JOIN users u ON ua.user_id = u.user_id " +
                     "ORDER BY ua.avg_rating_received DESC " +
                     "LIMIT ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    leaderboard.add(new String[]{
                        String.valueOf(rs.getInt("user_id")),
                        rs.getString("user_name"),
                        "0", // total_hours placeholder
                        String.valueOf(rs.getDouble("avg_rating_received")),
                        String.valueOf(rs.getInt("sessions_conducted"))
                    });
                }
            }
            LoggerUtil.logInfo("Retrieved leaderboard with " + leaderboard.size() + " entries");
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting leaderboard: " + e.getMessage());
            e.printStackTrace();
        }
        return leaderboard;
    }

    public List<String[]> getPopularSkills(int limit) {
        List<String[]> popularSkills = new ArrayList<>();
        String sql = "SELECT s.skill_id, s.skill_name, sa.total_sessions_offered, sa.avg_rating " +
                     "FROM skill_analytics sa " +
                     "JOIN skills s ON sa.skill_id = s.skill_id " +
                     "ORDER BY sa.total_sessions_offered DESC " +
                     "LIMIT ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    popularSkills.add(new String[]{
                        String.valueOf(rs.getInt("skill_id")),
                        rs.getString("skill_name"),
                        String.valueOf(rs.getInt("total_sessions_offered")),
                        String.valueOf(rs.getDouble("avg_rating")),
                        "0" // active_providers placeholder
                    });
                }
            }
            LoggerUtil.logInfo("Retrieved " + popularSkills.size() + " popular skills");
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting popular skills: " + e.getMessage());
            e.printStackTrace();
        }
        return popularSkills;
    }
}
