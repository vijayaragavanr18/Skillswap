package com.skillswap.exchange.service;

import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnalyticsService {

    public AnalyticsService() {}

    public String[] getUserAnalytics(int userId) {
        String sql = "SELECT sessions_completed, sessions_cancelled, total_hours_exchanged, " +
                     "avg_rating, skills_taught, skills_learned, total_earned, total_spent " +
                     "FROM user_analytics WHERE user_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                        String.valueOf(rs.getInt("sessions_completed")),
                        String.valueOf(rs.getInt("sessions_cancelled")),
                        String.valueOf(rs.getDouble("total_hours_exchanged")),
                        String.valueOf(rs.getDouble("avg_rating")),
                        String.valueOf(rs.getInt("skills_taught")),
                        String.valueOf(rs.getInt("skills_learned")),
                        String.valueOf(rs.getDouble("total_earned")),
                        String.valueOf(rs.getDouble("total_spent"))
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
                     "(SELECT COUNT(*) FROM sessions WHERE (provider_id = ? OR requester_id = ?) AND status = 'COMPLETED') AS sessions_completed, " +
                     "(SELECT COUNT(*) FROM sessions WHERE (provider_id = ? OR requester_id = ?) AND status = 'CANCELLED') AS sessions_cancelled, " +
                     "(SELECT COALESCE(SUM(EXTRACT(EPOCH FROM (end_time - start_time)) / 3600), 0) " +
                     " FROM sessions WHERE (provider_id = ? OR requester_id = ?) AND status = 'COMPLETED') AS total_hours, " +
                     "(SELECT COALESCE(AVG(rating), 0) FROM reviews WHERE reviewed_user_id = ?) AS avg_rating, " +
                     "(SELECT COUNT(DISTINCT skill_id) FROM sessions s JOIN skill_offerings so ON s.offering_id = so.id " +
                     " WHERE s.provider_id = ? AND s.status = 'COMPLETED') AS skills_taught, " +
                     "(SELECT COUNT(DISTINCT skill_id) FROM sessions s JOIN skill_offerings so ON s.offering_id = so.id " +
                     " WHERE s.requester_id = ? AND s.status = 'COMPLETED') AS skills_learned, " +
                     "(SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE receiver_id = ?) AS total_earned, " +
                     "(SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE sender_id = ?) AS total_spent";

        String upsert = "INSERT INTO user_analytics (user_id, sessions_completed, sessions_cancelled, " +
                        "total_hours_exchanged, avg_rating, skills_taught, skills_learned, " +
                        "total_earned, total_spent, updated_at) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW()) " +
                        "ON CONFLICT (user_id) DO UPDATE SET " +
                        "sessions_completed = ?, sessions_cancelled = ?, total_hours_exchanged = ?, " +
                        "avg_rating = ?, skills_taught = ?, skills_learned = ?, " +
                        "total_earned = ?, total_spent = ?, updated_at = NOW()";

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
            ps.setInt(10, userId);
            ps.setInt(11, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int sessionsCompleted = rs.getInt("sessions_completed");
                    int sessionsCancelled = rs.getInt("sessions_cancelled");
                    double totalHours = rs.getDouble("total_hours");
                    double avgRating = rs.getDouble("avg_rating");
                    int skillsTaught = rs.getInt("skills_taught");
                    int skillsLearned = rs.getInt("skills_learned");
                    double totalEarned = rs.getDouble("total_earned");
                    double totalSpent = rs.getDouble("total_spent");

                    try (PreparedStatement upsertPs = conn.prepareStatement(upsert)) {
                        // INSERT values
                        upsertPs.setInt(1, userId);
                        upsertPs.setInt(2, sessionsCompleted);
                        upsertPs.setInt(3, sessionsCancelled);
                        upsertPs.setDouble(4, totalHours);
                        upsertPs.setDouble(5, avgRating);
                        upsertPs.setInt(6, skillsTaught);
                        upsertPs.setInt(7, skillsLearned);
                        upsertPs.setDouble(8, totalEarned);
                        upsertPs.setDouble(9, totalSpent);
                        // ON CONFLICT UPDATE values
                        upsertPs.setInt(10, sessionsCompleted);
                        upsertPs.setInt(11, sessionsCancelled);
                        upsertPs.setDouble(12, totalHours);
                        upsertPs.setDouble(13, avgRating);
                        upsertPs.setInt(14, skillsTaught);
                        upsertPs.setInt(15, skillsLearned);
                        upsertPs.setDouble(16, totalEarned);
                        upsertPs.setDouble(17, totalSpent);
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
        String sql = "SELECT total_sessions, avg_rating, active_providers " +
                     "FROM skill_analytics WHERE skill_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, skillId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                        String.valueOf(rs.getInt("total_sessions")),
                        String.valueOf(rs.getDouble("avg_rating")),
                        String.valueOf(rs.getInt("active_providers"))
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
                     "(SELECT COUNT(*) FROM sessions s JOIN skill_offerings so ON s.offering_id = so.id " +
                     " WHERE so.skill_id = ? AND s.status = 'COMPLETED') AS total_sessions, " +
                     "(SELECT COALESCE(AVG(r.rating), 0) FROM reviews r " +
                     " JOIN sessions s ON r.session_id = s.id " +
                     " JOIN skill_offerings so ON s.offering_id = so.id " +
                     " WHERE so.skill_id = ?) AS avg_rating, " +
                     "(SELECT COUNT(DISTINCT so.provider_id) FROM skill_offerings so " +
                     " WHERE so.skill_id = ? AND so.is_active = true) AS active_providers";

        String upsert = "INSERT INTO skill_analytics (skill_id, total_sessions, avg_rating, active_providers, updated_at) " +
                        "VALUES (?, ?, ?, ?, NOW()) " +
                        "ON CONFLICT (skill_id) DO UPDATE SET " +
                        "total_sessions = ?, avg_rating = ?, active_providers = ?, updated_at = NOW()";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, skillId);
            ps.setInt(2, skillId);
            ps.setInt(3, skillId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int totalSessions = rs.getInt("total_sessions");
                    double avgRating = rs.getDouble("avg_rating");
                    int activeProviders = rs.getInt("active_providers");

                    try (PreparedStatement upsertPs = conn.prepareStatement(upsert)) {
                        upsertPs.setInt(1, skillId);
                        upsertPs.setInt(2, totalSessions);
                        upsertPs.setDouble(3, avgRating);
                        upsertPs.setInt(4, activeProviders);
                        upsertPs.setInt(5, totalSessions);
                        upsertPs.setDouble(6, avgRating);
                        upsertPs.setInt(7, activeProviders);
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
        String sql = "SELECT u.id, u.first_name || ' ' || u.last_name AS user_name, " +
                     "ua.total_hours_exchanged, ua.avg_rating, ua.sessions_completed " +
                     "FROM user_analytics ua " +
                     "JOIN users u ON ua.user_id = u.id " +
                     "ORDER BY ua.total_hours_exchanged DESC " +
                     "LIMIT ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    leaderboard.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("user_name"),
                        String.valueOf(rs.getDouble("total_hours_exchanged")),
                        String.valueOf(rs.getDouble("avg_rating")),
                        String.valueOf(rs.getInt("sessions_completed"))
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
        String sql = "SELECT s.id, s.name, sa.total_sessions, sa.avg_rating, sa.active_providers " +
                     "FROM skill_analytics sa " +
                     "JOIN skills s ON sa.skill_id = s.id " +
                     "ORDER BY sa.total_sessions DESC " +
                     "LIMIT ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    popularSkills.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("name"),
                        String.valueOf(rs.getInt("total_sessions")),
                        String.valueOf(rs.getDouble("avg_rating")),
                        String.valueOf(rs.getInt("active_providers"))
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
