package com.skillswap.exchange.dao.impl;

import com.skillswap.exchange.dao.interfaces.SessionDAO;
import com.skillswap.exchange.enums.SessionStatus;
import com.skillswap.exchange.models.sessions.Session;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of SessionDAO with full CRUD operations.
 */
public class SessionDAOImpl implements SessionDAO {
    private Connection connection;

    public SessionDAOImpl() {
        this.connection = DBConnection.getInstance().getConnection();
    }

    @Override
    public void createSession(Session session) throws SQLException {
        String sql = "INSERT INTO sessions (booking_id, provider_id, receiver_id, skill_id, " +
                     "scheduled_time, duration_minutes, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING session_id";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, session.getBookingId());
            pstmt.setInt(2, session.getProviderId());
            pstmt.setInt(3, session.getReceiverId());
            pstmt.setInt(4, session.getSkillId());
            pstmt.setTimestamp(5, session.getScheduledTime());
            pstmt.setInt(6, session.getDurationMinutes());
            pstmt.setString(7, session.getStatus() != null ? session.getStatus().name() : "SCHEDULED");

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                session.setSessionId(rs.getInt("session_id"));
            }
            LoggerUtil.info("Session created: ID " + session.getSessionId()
                    + " (Provider: " + session.getProviderId() + " -> Receiver: " + session.getReceiverId() + ")");
        }
    }

    @Override
    public Session getSessionById(int sessionId) throws SQLException {
        String sql = "SELECT * FROM sessions WHERE session_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, sessionId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
            return null;
        }
    }

    @Override
    public List<Session> getSessionsByProvider(int providerId) throws SQLException {
        String sql = "SELECT * FROM sessions WHERE provider_id = ? ORDER BY scheduled_time DESC";
        List<Session> sessions = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, providerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                sessions.add(mapResultSet(rs));
            }
        }
        return sessions;
    }

    @Override
    public List<Session> getSessionsByReceiver(int receiverId) throws SQLException {
        String sql = "SELECT * FROM sessions WHERE receiver_id = ? ORDER BY scheduled_time DESC";
        List<Session> sessions = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, receiverId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                sessions.add(mapResultSet(rs));
            }
        }
        return sessions;
    }

    public List<Session> getSessionsByUser(int userId) throws SQLException {
        String sql = "SELECT * FROM sessions WHERE provider_id = ? OR receiver_id = ? ORDER BY scheduled_time DESC";
        List<Session> sessions = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                sessions.add(mapResultSet(rs));
            }
        }
        return sessions;
    }

    @Override
    public List<Session> getUpcomingSessions() throws SQLException {
        String sql = "SELECT * FROM sessions WHERE scheduled_time > NOW() AND status = 'SCHEDULED' " +
                     "ORDER BY scheduled_time ASC";
        List<Session> sessions = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                sessions.add(mapResultSet(rs));
            }
        }
        return sessions;
    }

    @Override
    public void updateSession(Session session) throws SQLException {
        String sql = "UPDATE sessions SET booking_id = ?, provider_id = ?, receiver_id = ?, skill_id = ?, " +
                     "scheduled_time = ?, actual_start_time = ?, actual_end_time = ?, duration_minutes = ?, " +
                     "status = ?, session_notes = ?, provider_attended = ?, receiver_attended = ?, " +
                     "credits_transferred = ?, completion_timestamp = ? WHERE session_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, session.getBookingId());
            pstmt.setInt(2, session.getProviderId());
            pstmt.setInt(3, session.getReceiverId());
            pstmt.setInt(4, session.getSkillId());
            pstmt.setTimestamp(5, session.getScheduledTime());
            pstmt.setTimestamp(6, session.getActualStartTime());
            pstmt.setTimestamp(7, session.getActualEndTime());
            pstmt.setInt(8, session.getDurationMinutes());
            pstmt.setString(9, session.getStatus() != null ? session.getStatus().name() : "SCHEDULED");
            pstmt.setString(10, session.getSessionNotes());
            pstmt.setBoolean(11, session.isProviderAttended());
            pstmt.setBoolean(12, session.isReceiverAttended());
            pstmt.setInt(13, session.getCreditsTransferred());
            pstmt.setTimestamp(14, session.getCompletionTimestamp());
            pstmt.setInt(15, session.getSessionId());
            pstmt.executeUpdate();
            LoggerUtil.info("Session updated: ID " + session.getSessionId());
        }
    }

    @Override
    public void updateSessionStatus(int sessionId, SessionStatus status) throws SQLException {
        String sql = "UPDATE sessions SET status = ? WHERE session_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setInt(2, sessionId);
            pstmt.executeUpdate();
            LoggerUtil.info("Session " + sessionId + " status updated to " + status);
        }
    }

    @Override
    public List<Session> getSessionsInNext24Hours() throws SQLException {
        String sql = "SELECT * FROM sessions WHERE scheduled_time BETWEEN NOW() AND NOW() + INTERVAL '24 hours' " +
                     "AND status = 'SCHEDULED' ORDER BY scheduled_time ASC";
        List<Session> sessions = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                sessions.add(mapResultSet(rs));
            }
        }
        return sessions;
    }

    /**
     * Maps a ResultSet row to a Session object.
     */
    private Session mapResultSet(ResultSet rs) throws SQLException {
        Session session = new Session();
        session.setSessionId(rs.getInt("session_id"));
        session.setBookingId(rs.getInt("booking_id"));
        session.setProviderId(rs.getInt("provider_id"));
        session.setReceiverId(rs.getInt("receiver_id"));
        session.setSkillId(rs.getInt("skill_id"));
        session.setScheduledTime(rs.getTimestamp("scheduled_time"));
        session.setActualStartTime(rs.getTimestamp("actual_start_time"));
        session.setActualEndTime(rs.getTimestamp("actual_end_time"));
        session.setDurationMinutes(rs.getInt("duration_minutes"));
        try {
            String status = rs.getString("status");
            if (status != null) {
                session.setStatus(SessionStatus.valueOf(status));
            }
        } catch (IllegalArgumentException e) {
            session.setStatus(SessionStatus.SCHEDULED);
        }
        session.setSessionNotes(rs.getString("session_notes"));
        session.setProviderAttended(rs.getBoolean("provider_attended"));
        session.setReceiverAttended(rs.getBoolean("receiver_attended"));
        session.setCreditsTransferred(rs.getInt("credits_transferred"));
        session.setCompletionTimestamp(rs.getTimestamp("completion_timestamp"));
        return session;
    }
}
