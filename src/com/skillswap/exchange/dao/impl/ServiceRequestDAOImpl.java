package com.skillswap.exchange.dao.impl;

import com.skillswap.exchange.dao.interfaces.ServiceRequestDAO;
import com.skillswap.exchange.enums.RequestStatus;
import com.skillswap.exchange.enums.ServiceMode;
import com.skillswap.exchange.models.requests.ServiceRequest;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of ServiceRequestDAO with full CRUD operations.
 */
public class ServiceRequestDAOImpl implements ServiceRequestDAO {
    private Connection connection;

    public ServiceRequestDAOImpl() {
        this.connection = DBConnection.getInstance().getConnection();
    }

    @Override
    public void createRequest(ServiceRequest request) throws SQLException {
        String sql = "INSERT INTO service_requests (requester_id, skill_category, title, description, " +
                     "preferred_skill_level, preferred_date, preferred_time_slot, service_mode, " +
                     "max_distance_km, urgency_score, budget_credits, status, expiry_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING request_id";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, request.getRequesterId());
            pstmt.setString(2, request.getSkillCategory());
            pstmt.setString(3, request.getTitle());
            pstmt.setString(4, request.getDescription());
            pstmt.setString(5, request.getPreferredSkillLevel());
            pstmt.setDate(6, request.getPreferredDate());
            pstmt.setTime(7, request.getPreferredTimeSlot());
            pstmt.setString(8, request.getServiceMode() != null ? request.getServiceMode().name() : "ONLINE");
            pstmt.setDouble(9, request.getMaxDistanceKm());
            pstmt.setInt(10, request.getUrgencyScore());
            pstmt.setInt(11, request.getBudgetCredits());
            pstmt.setString(12, request.getStatus() != null ? request.getStatus().name() : "OPEN");
            pstmt.setTimestamp(13, request.getExpiryDate());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                request.setRequestId(rs.getInt("request_id"));
            }
            LoggerUtil.info("Service request created: " + request.getTitle() + " (ID: " + request.getRequestId() + ")");
        }
    }

    @Override
    public ServiceRequest getRequestById(int requestId) throws SQLException {
        String sql = "SELECT * FROM service_requests WHERE request_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, requestId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
            return null;
        }
    }

    @Override
    public List<ServiceRequest> getRequestsByUser(int userId) throws SQLException {
        String sql = "SELECT * FROM service_requests WHERE requester_id = ? ORDER BY created_date DESC";
        List<ServiceRequest> requests = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                requests.add(mapResultSet(rs));
            }
        }
        return requests;
    }

    public List<ServiceRequest> getRequestsBySeeker(int seekerId) throws SQLException {
        return getRequestsByUser(seekerId);
    }

    @Override
    public List<ServiceRequest> getOpenRequests() throws SQLException {
        String sql = "SELECT * FROM service_requests WHERE status = 'OPEN' ORDER BY urgency_score DESC, created_date ASC";
        List<ServiceRequest> requests = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                requests.add(mapResultSet(rs));
            }
        }
        return requests;
    }

    @Override
    public List<ServiceRequest> getExpiredRequests() throws SQLException {
        String sql = "SELECT * FROM service_requests WHERE expiry_date < NOW() AND status = 'OPEN'";
        List<ServiceRequest> requests = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                requests.add(mapResultSet(rs));
            }
        }
        return requests;
    }

    @Override
    public void updateRequest(ServiceRequest request) throws SQLException {
        String sql = "UPDATE service_requests SET skill_category = ?, title = ?, description = ?, " +
                     "preferred_skill_level = ?, preferred_date = ?, preferred_time_slot = ?, " +
                     "service_mode = ?, max_distance_km = ?, urgency_score = ?, budget_credits = ?, " +
                     "status = ?, expiry_date = ?, matched_offering_id = ? WHERE request_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, request.getSkillCategory());
            pstmt.setString(2, request.getTitle());
            pstmt.setString(3, request.getDescription());
            pstmt.setString(4, request.getPreferredSkillLevel());
            pstmt.setDate(5, request.getPreferredDate());
            pstmt.setTime(6, request.getPreferredTimeSlot());
            pstmt.setString(7, request.getServiceMode() != null ? request.getServiceMode().name() : "ONLINE");
            pstmt.setDouble(8, request.getMaxDistanceKm());
            pstmt.setInt(9, request.getUrgencyScore());
            pstmt.setInt(10, request.getBudgetCredits());
            pstmt.setString(11, request.getStatus() != null ? request.getStatus().name() : "OPEN");
            pstmt.setTimestamp(12, request.getExpiryDate());
            if (request.getMatchedOfferingId() != null) {
                pstmt.setInt(13, request.getMatchedOfferingId());
            } else {
                pstmt.setNull(13, Types.INTEGER);
            }
            pstmt.setInt(14, request.getRequestId());
            pstmt.executeUpdate();
            LoggerUtil.info("Service request updated: ID " + request.getRequestId());
        }
    }

    @Override
    public void deleteRequest(int requestId) throws SQLException {
        String sql = "DELETE FROM service_requests WHERE request_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, requestId);
            pstmt.executeUpdate();
            LoggerUtil.info("Service request deleted: ID " + requestId);
        }
    }

    @Override
    public void updateStatus(int requestId, RequestStatus status) throws SQLException {
        String sql = "UPDATE service_requests SET status = ? WHERE request_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setInt(2, requestId);
            pstmt.executeUpdate();
            LoggerUtil.info("Service request " + requestId + " status updated to " + status);
        }
    }

    /**
     * Maps a ResultSet row to a ServiceRequest object.
     */
    private ServiceRequest mapResultSet(ResultSet rs) throws SQLException {
        ServiceRequest request = new ServiceRequest();
        request.setRequestId(rs.getInt("request_id"));
        request.setRequesterId(rs.getInt("requester_id"));
        request.setSeekerId(rs.getInt("requester_id"));
        request.setSkillCategory(rs.getString("skill_category"));
        request.setTitle(rs.getString("title"));
        request.setDescription(rs.getString("description"));
        request.setPreferredSkillLevel(rs.getString("preferred_skill_level"));
        request.setPreferredDate(rs.getDate("preferred_date"));
        request.setPreferredTimeSlot(rs.getTime("preferred_time_slot"));
        try {
            String mode = rs.getString("service_mode");
            if (mode != null) {
                request.setServiceMode(ServiceMode.valueOf(mode));
            }
        } catch (IllegalArgumentException e) {
            request.setServiceMode(ServiceMode.ONLINE);
        }
        request.setMaxDistanceKm(rs.getDouble("max_distance_km"));
        request.setUrgencyScore(rs.getInt("urgency_score"));
        request.setBudgetCredits(rs.getInt("budget_credits"));
        try {
            String status = rs.getString("status");
            if (status != null) {
                request.setStatus(RequestStatus.valueOf(status));
            }
        } catch (IllegalArgumentException e) {
            request.setStatus(RequestStatus.OPEN);
        }
        request.setCreatedDate(rs.getTimestamp("created_date"));
        request.setExpiryDate(rs.getTimestamp("expiry_date"));
        int matchedId = rs.getInt("matched_offering_id");
        if (!rs.wasNull()) {
            request.setMatchedOfferingId(matchedId);
        }
        return request;
    }
}
