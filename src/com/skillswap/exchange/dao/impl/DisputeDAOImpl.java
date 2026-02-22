package com.skillswap.exchange.dao.impl;

import com.skillswap.exchange.dao.interfaces.DisputeDAO;
import com.skillswap.exchange.enums.DisputeStatus;
import com.skillswap.exchange.models.disputes.Dispute;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of DisputeDAO with full CRUD operations.
 */
public class DisputeDAOImpl implements DisputeDAO {
    private Connection connection;

    public DisputeDAOImpl() {
        this.connection = DBConnection.getInstance().getConnection();
    }

    @Override
    public void createDispute(Dispute dispute) throws SQLException {
        String sql = "INSERT INTO disputes (session_id, raised_by, against_user, dispute_type, " +
                     "description, evidence_url, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING dispute_id";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, dispute.getSessionId());
            pstmt.setInt(2, dispute.getRaisedBy());
            pstmt.setInt(3, dispute.getAgainstUser());
            pstmt.setString(4, dispute.getDisputeType());
            pstmt.setString(5, dispute.getDescription());
            pstmt.setString(6, dispute.getEvidenceUrl());
            pstmt.setString(7, dispute.getStatus() != null ? dispute.getStatus().name() : "RAISED");

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                dispute.setDisputeId(rs.getInt("dispute_id"));
            }
            LoggerUtil.info("Dispute created: ID " + dispute.getDisputeId()
                    + " (Session: " + dispute.getSessionId() + ", Type: " + dispute.getDisputeType() + ")");
        }
    }

    @Override
    public Dispute getDisputeById(int disputeId) throws SQLException {
        String sql = "SELECT * FROM disputes WHERE dispute_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, disputeId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
            return null;
        }
    }

    @Override
    public List<Dispute> getDisputesByUser(int userId) throws SQLException {
        String sql = "SELECT * FROM disputes WHERE raised_by = ? OR against_user = ? ORDER BY raised_date DESC";
        List<Dispute> disputes = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                disputes.add(mapResultSet(rs));
            }
        }
        return disputes;
    }

    @Override
    public List<Dispute> getDisputesBySession(int sessionId) throws SQLException {
        String sql = "SELECT * FROM disputes WHERE session_id = ? ORDER BY raised_date DESC";
        List<Dispute> disputes = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, sessionId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                disputes.add(mapResultSet(rs));
            }
        }
        return disputes;
    }

    @Override
    public void updateDispute(Dispute dispute) throws SQLException {
        String sql = "UPDATE disputes SET dispute_type = ?, description = ?, evidence_url = ?, " +
                     "status = ?, mediator_id = ?, resolution_notes = ?, resolution_action = ?, " +
                     "resolved_date = ? WHERE dispute_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, dispute.getDisputeType());
            pstmt.setString(2, dispute.getDescription());
            pstmt.setString(3, dispute.getEvidenceUrl());
            pstmt.setString(4, dispute.getStatus() != null ? dispute.getStatus().name() : "RAISED");
            if (dispute.getMediatorId() != null) {
                pstmt.setInt(5, dispute.getMediatorId());
            } else {
                pstmt.setNull(5, Types.INTEGER);
            }
            pstmt.setString(6, dispute.getResolutionNotes());
            pstmt.setString(7, dispute.getResolutionAction());
            pstmt.setTimestamp(8, dispute.getResolvedDate());
            pstmt.setInt(9, dispute.getDisputeId());
            pstmt.executeUpdate();
            LoggerUtil.info("Dispute updated: ID " + dispute.getDisputeId());
        }
    }

    @Override
    public List<Dispute> getOpenDisputes() throws SQLException {
        String sql = "SELECT * FROM disputes WHERE status = 'RAISED' OR status = 'UNDER_REVIEW' " +
                     "ORDER BY raised_date ASC";
        List<Dispute> disputes = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                disputes.add(mapResultSet(rs));
            }
        }
        return disputes;
    }

    /**
     * Maps a ResultSet row to a Dispute object using the DisputeStatus enum.
     */
    private Dispute mapResultSet(ResultSet rs) throws SQLException {
        Dispute dispute = new Dispute();
        dispute.setDisputeId(rs.getInt("dispute_id"));
        dispute.setSessionId(rs.getInt("session_id"));
        dispute.setRaisedBy(rs.getInt("raised_by"));
        dispute.setAgainstUser(rs.getInt("against_user"));
        dispute.setDisputeType(rs.getString("dispute_type"));
        dispute.setDescription(rs.getString("description"));
        dispute.setEvidenceUrl(rs.getString("evidence_url"));
        try {
            String status = rs.getString("status");
            if (status != null) {
                dispute.setStatus(DisputeStatus.valueOf(status));
            }
        } catch (IllegalArgumentException e) {
            dispute.setStatus(DisputeStatus.RAISED);
        }
        int mediatorId = rs.getInt("mediator_id");
        if (!rs.wasNull()) {
            dispute.setMediatorId(mediatorId);
        }
        dispute.setResolutionNotes(rs.getString("resolution_notes"));
        dispute.setResolutionAction(rs.getString("resolution_action"));
        dispute.setRaisedDate(rs.getTimestamp("raised_date"));
        dispute.setResolvedDate(rs.getTimestamp("resolved_date"));
        return dispute;
    }
}
