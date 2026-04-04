package com.skillswap.exchange.service;

import com.skillswap.exchange.enums.DisputeStatus;
import com.skillswap.exchange.exceptions.DisputeAlreadyExistsException;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DisputeService {

    public DisputeService() {}

    public void raiseDispute(int sessionId, int raisedByUserId, String reason, String disputeText)
            throws DisputeAlreadyExistsException {
        String checkSql = "SELECT COUNT(*) FROM disputes WHERE session_id = ? AND raised_by_user_id = ? AND status = ?";
        String insertSql = "INSERT INTO disputes (session_id, raised_by_user_id, reason, dispute_text, status, raised_date) " +
                           "VALUES (?, ?, ?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setInt(1, sessionId);
                checkPs.setInt(2, raisedByUserId);
                checkPs.setString(3, DisputeStatus.RAISED.name());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new DisputeAlreadyExistsException(
                            "An active dispute already exists for session " + sessionId + " by user " + raisedByUserId);
                    }
                }
            }
            try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                insertPs.setInt(1, sessionId);
                insertPs.setInt(2, raisedByUserId);
                insertPs.setString(3, reason);
                insertPs.setString(4, disputeText);
                insertPs.setString(5, DisputeStatus.RAISED.name());
                insertPs.executeUpdate();
                LoggerUtil.logInfo("Dispute raised for session " + sessionId + " by user " + raisedByUserId);
            }
        } catch (SQLException e) {
            LoggerUtil.logError("Error raising dispute: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public String[] getDisputeById(int disputeId) {
        String sql = "SELECT d.dispute_id, d.session_id, d.raised_by_user_id, d.reason, d.dispute_text, " +
                     "d.status, d.resolved_by_mediator_id, d.resolution_notes, d.raised_date, d.resolved_date " +
                     "FROM disputes d WHERE d.dispute_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, disputeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                        String.valueOf(rs.getInt("dispute_id")),
                        String.valueOf(rs.getInt("session_id")),
                        String.valueOf(rs.getInt("raised_by_user_id")),
                        rs.getString("reason"),
                        rs.getString("dispute_text"),
                        rs.getString("status"),
                        String.valueOf(rs.getInt("resolved_by_mediator_id")),
                        rs.getString("resolution_notes"),
                        rs.getString("raised_date"),
                        rs.getString("resolved_date")
                    };
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting dispute " + disputeId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public List<String[]> getDisputesByUser(int userId) {
        List<String[]> disputes = new ArrayList<>();
        String sql = "SELECT d.dispute_id, d.session_id, d.raised_by_user_id, d.reason, d.dispute_text, " +
                     "d.status, d.resolution_notes, d.raised_date " +
                     "FROM disputes d " +
                     "WHERE d.raised_by_user_id = ? " +
                     "ORDER BY d.raised_date DESC";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    disputes.add(new String[]{
                        String.valueOf(rs.getInt("dispute_id")),
                        String.valueOf(rs.getInt("session_id")),
                        String.valueOf(rs.getInt("raised_by_user_id")),
                        rs.getString("reason"),
                        rs.getString("dispute_text"),
                        rs.getString("status"),
                        rs.getString("resolution_notes"),
                        rs.getString("raised_date")
                    });
                }
            }
            LoggerUtil.logInfo("Retrieved " + disputes.size() + " disputes for user " + userId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error getting disputes for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return disputes;
    }

    public void resolveDispute(int disputeId, int mediatorId, String resolutionNotes) {
        String sql = "UPDATE disputes SET status = ?, resolved_by_mediator_id = ?, resolution_notes = ?, " +
                     "resolved_date = NOW() WHERE dispute_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, DisputeStatus.RESOLVED.name());
            ps.setInt(2, mediatorId);
            ps.setString(3, resolutionNotes);
            ps.setInt(4, disputeId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                LoggerUtil.logInfo("Dispute " + disputeId + " resolved by mediator " + mediatorId);
            } else {
                LoggerUtil.logError("Dispute " + disputeId + " not found for resolution");
            }
        } catch (SQLException e) {
            LoggerUtil.logError("Error resolving dispute " + disputeId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void addEvidence(int disputeId, int submittedByUserId, String evidenceType, String description) {
        String sql = "INSERT INTO evidence (dispute_id, submitted_by_user_id, evidence_type, description, submission_date) " +
                     "VALUES (?, ?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, disputeId);
            ps.setInt(2, submittedByUserId);
            ps.setString(3, evidenceType);
            ps.setString(4, description);
            ps.executeUpdate();
            LoggerUtil.logInfo("Evidence added to dispute " + disputeId + " by user " + submittedByUserId);
        } catch (SQLException e) {
            LoggerUtil.logError("Error adding evidence to dispute " + disputeId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
