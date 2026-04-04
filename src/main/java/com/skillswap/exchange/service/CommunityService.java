package com.skillswap.exchange.service;

import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommunityService {

    public CommunityService() {}

    // ── Skill Circles ──────────────────────────────────────────────────

    public void createSkillCircle(String name, String description, String category, int createdBy) {
        String sql = "INSERT INTO skill_circles (circle_name, description, skill_category, creator_id, created_date) " +
                     "VALUES (?, ?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setString(3, category);
            ps.setInt(4, createdBy);
            ps.executeUpdate();
            LoggerUtil.logInfo("Skill circle created: " + name + " by user " + createdBy);
        } catch (SQLException e) {
            LoggerUtil.logError("Error creating skill circle: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void joinSkillCircle(int circleId, int userId, String role) {
        if (role == null || role.isEmpty()) {
            role = "MEMBER";
        }
        String sql = "INSERT INTO circle_members (circle_id, user_id, role, joined_date) " +
                     "VALUES (?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, circleId);
            ps.setInt(2, userId);
            ps.setString(3, role);
            ps.executeUpdate();
            LoggerUtil.logInfo("User " + userId + " joined skill circle " + circleId + " as " + role);
        } catch (SQLException e) {
            LoggerUtil.logError("Error joining skill circle: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<String[]> getSkillCircles() {
        List<String[]> circles = new ArrayList<>();
        String sql = "SELECT circle_id, circle_name, description, skill_category, creator_id, created_date FROM skill_circles " +
                     "ORDER BY created_date DESC";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                circles.add(new String[]{
                    String.valueOf(rs.getInt("circle_id")),
                    rs.getString("circle_name"),
                    rs.getString("description"),
                    rs.getString("skill_category"),
                    String.valueOf(rs.getInt("creator_id")),
                    rs.getString("created_date")
                });
            }
            LoggerUtil.logInfo("Retrieved " + circles.size() + " skill circles");
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting skill circles: " + e.getMessage());
            e.printStackTrace();
        }
        return circles;
    }

    public List<String[]> getCircleMembers(int circleId) {
        List<String[]> members = new ArrayList<>();
        String sql = "SELECT cm.membership_id, u.full_name AS member_name, " +
                     "cm.role, cm.joined_date " +
                     "FROM circle_members cm " +
                     "JOIN users u ON cm.user_id = u.user_id " +
                     "WHERE cm.circle_id = ? " +
                     "ORDER BY cm.joined_date";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, circleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(new String[]{
                        String.valueOf(rs.getInt("membership_id")),
                        rs.getString("member_name"),
                        rs.getString("role"),
                        rs.getString("joined_date")
                    });
                }
            }
            LoggerUtil.logInfo("Retrieved " + members.size() + " members for circle " + circleId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting circle members: " + e.getMessage());
            e.printStackTrace();
        }
        return members;
    }

    // ── Events ─────────────────────────────────────────────────────────

    public void createEvent(String title, String description, int organizerId,
                            Timestamp eventDate, String location, int maxParticipants) {
        String sql = "INSERT INTO community_events (event_name, description, organizer_id, event_date, " +
                     "location, max_participants, created_date) VALUES (?, ?, ?, ?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setInt(3, organizerId);
            ps.setTimestamp(4, eventDate);
            ps.setString(5, location);
            ps.setInt(6, maxParticipants);
            ps.executeUpdate();
            LoggerUtil.logInfo("Community event created: " + title + " by organizer " + organizerId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error creating event: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void joinEvent(int eventId, int userId) {
        String sql = "INSERT INTO event_participants (event_id, user_id, registered_date) " +
                     "VALUES (?, ?, NOW())";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            ps.setInt(2, userId);
            ps.executeUpdate();
            LoggerUtil.logInfo("User " + userId + " joined event " + eventId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error joining event: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<String[]> getUpcomingEvents() {
        List<String[]> events = new ArrayList<>();
        String sql = "SELECT event_id, event_name, description, organizer_id, event_date, location, max_participants " +
                     "FROM community_events WHERE event_date > NOW() ORDER BY event_date ASC";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                events.add(new String[]{
                    String.valueOf(rs.getInt("event_id")),
                    rs.getString("event_name"),
                    rs.getString("description"),
                    String.valueOf(rs.getInt("organizer_id")),
                    rs.getString("event_date"),
                    rs.getString("location"),
                    String.valueOf(rs.getInt("max_participants"))
                });
            }
            LoggerUtil.logInfo("Retrieved " + events.size() + " upcoming events");
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting upcoming events: " + e.getMessage());
            e.printStackTrace();
        }
        return events;
    }

    // ── Discussions ────────────────────────────────────────────────────

    public void createDiscussion(int circleId, int authorId, String title, String content) {
        String sql = "INSERT INTO discussions (circle_id, user_id, title, content, created_date) " +
                     "VALUES (?, ?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, circleId);
            ps.setInt(2, authorId);
            ps.setString(3, title);
            ps.setString(4, content);
            ps.executeUpdate();
            LoggerUtil.logInfo("Discussion created in circle " + circleId + " by user " + authorId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error creating discussion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<String[]> getDiscussions(int circleId) {
        List<String[]> discussions = new ArrayList<>();
        String sql = "SELECT d.discussion_id, d.title, d.content, " +
                     "u.full_name AS author_name, d.created_date " +
                     "FROM discussions d " +
                     "JOIN users u ON d.user_id = u.user_id " +
                     "WHERE d.circle_id = ? " +
                     "ORDER BY d.created_date DESC";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, circleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    discussions.add(new String[]{
                        String.valueOf(rs.getInt("discussion_id")),
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getString("author_name"),
                        rs.getString("created_date")
                    });
                }
            }
            LoggerUtil.logInfo("Retrieved " + discussions.size() + " discussions for circle " + circleId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting discussions: " + e.getMessage());
            e.printStackTrace();
        }
        return discussions;
    }

    // ── Success Stories ────────────────────────────────────────────────

    public void shareSuccessStory(int userId, int sessionId, String title, String story) {
        String sql = "INSERT INTO success_stories (user_id, session_id, title, story_text, created_date) " +
                     "VALUES (?, ?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, sessionId);
            ps.setString(3, title);
            ps.setString(4, story);
            ps.executeUpdate();
            LoggerUtil.logInfo("Success story shared by user " + userId + " for session " + sessionId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error sharing success story: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<String[]> getSuccessStories() {
        List<String[]> stories = new ArrayList<>();
        String sql = "SELECT ss.story_id, ss.title, ss.story_text, " +
                     "u.full_name AS author_name, " +
                     "ss.session_id, ss.created_date " +
                     "FROM success_stories ss " +
                     "JOIN users u ON ss.user_id = u.user_id " +
                     "ORDER BY ss.created_date DESC";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                stories.add(new String[]{
                    String.valueOf(rs.getInt("story_id")),
                    rs.getString("title"),
                    rs.getString("story_text"),
                    rs.getString("author_name"),
                    String.valueOf(rs.getInt("session_id")),
                    rs.getString("created_date")
                });
            }
            LoggerUtil.logInfo("Retrieved " + stories.size() + " success stories");
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting success stories: " + e.getMessage());
            e.printStackTrace();
        }
        return stories;
    }
}
