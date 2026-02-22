package com.skillswap.exchange.dao.impl;

import com.skillswap.exchange.dao.interfaces.SkillOfferingDAO;
import com.skillswap.exchange.models.offerings.SkillOffering;
import com.skillswap.exchange.enums.ServiceMode;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of SkillOfferingDAO.
 */
public class SkillOfferingDAOImpl implements SkillOfferingDAO {
    private Connection connection;

    public SkillOfferingDAOImpl() {
        this.connection = DBConnection.getInstance().getConnection();
    }

    @Override
    public SkillOffering createOffering(SkillOffering offering) throws SQLException {
        String sql = "INSERT INTO skill_offerings (provider_id, skill_id, title, description, duration_minutes, " +
                     "service_mode, service_radius_km, max_participants, prerequisites, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING offering_id";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, offering.getProviderId());
            pstmt.setInt(2, offering.getSkillId());
            pstmt.setString(3, offering.getTitle());
            pstmt.setString(4, offering.getDescription());
            pstmt.setInt(5, offering.getDurationMinutes());
            pstmt.setString(6, offering.getServiceMode() != null ? offering.getServiceMode().name() : "ONLINE");
            pstmt.setDouble(7, offering.getServiceRadiusKm());
            pstmt.setInt(8, offering.getMaxParticipants());
            pstmt.setString(9, offering.getPrerequisites());
            pstmt.setBoolean(10, true);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                offering.setOfferingId(rs.getInt("offering_id"));
            }
            LoggerUtil.info("Offering created: " + offering.getTitle() + " (ID: " + offering.getOfferingId() + ")");
            return offering;
        }
    }

    @Override
    public SkillOffering getOfferingById(int offeringId) throws SQLException {
        String sql = "SELECT * FROM skill_offerings WHERE offering_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, offeringId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return mapResultSet(rs);
            return null;
        }
    }

    @Override
    public List<SkillOffering> getOfferingsByProvider(int providerId) throws SQLException {
        String sql = "SELECT * FROM skill_offerings WHERE provider_id = ? AND is_active = true ORDER BY created_date DESC";
        return executeQuery(sql, providerId);
    }

    @Override
    public List<SkillOffering> getOfferingsBySkillCategory(String category) throws SQLException {
        String sql = "SELECT so.* FROM skill_offerings so JOIN skills s ON so.skill_id = s.skill_id " +
                     "WHERE s.skill_category = ? AND so.is_active = true ORDER BY so.average_rating DESC";
        List<SkillOffering> offerings = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) offerings.add(mapResultSet(rs));
        }
        return offerings;
    }

    @Override
    public List<SkillOffering> getAllActiveOfferings() throws SQLException {
        String sql = "SELECT * FROM skill_offerings WHERE is_active = true ORDER BY average_rating DESC, total_bookings DESC";
        return executeQuery(sql, -1);
    }

    @Override
    public void updateOffering(SkillOffering offering) throws SQLException {
        String sql = "UPDATE skill_offerings SET title = ?, description = ?, duration_minutes = ?, " +
                     "service_mode = ?, max_participants = ?, prerequisites = ?, is_active = ? WHERE offering_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, offering.getTitle());
            pstmt.setString(2, offering.getDescription());
            pstmt.setInt(3, offering.getDurationMinutes());
            pstmt.setString(4, offering.getServiceMode() != null ? offering.getServiceMode().name() : "ONLINE");
            pstmt.setInt(5, offering.getMaxParticipants());
            pstmt.setString(6, offering.getPrerequisites());
            pstmt.setBoolean(7, offering.isActive());
            pstmt.setInt(8, offering.getOfferingId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void deleteOffering(int offeringId) throws SQLException {
        String sql = "UPDATE skill_offerings SET is_active = false WHERE offering_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, offeringId);
            pstmt.executeUpdate();
        }
    }

    @Override
    public void updateRating(int offeringId, double newRating) throws SQLException {
        String sql = "UPDATE skill_offerings SET average_rating = ? WHERE offering_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDouble(1, newRating);
            pstmt.setInt(2, offeringId);
            pstmt.executeUpdate();
        }
    }

    private List<SkillOffering> executeQuery(String sql, int param) throws SQLException {
        List<SkillOffering> offerings = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            if (param >= 0) pstmt.setInt(1, param);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) offerings.add(mapResultSet(rs));
        }
        return offerings;
    }

    private SkillOffering mapResultSet(ResultSet rs) throws SQLException {
        SkillOffering offering = new SkillOffering();
        offering.setOfferingId(rs.getInt("offering_id"));
        offering.setProviderId(rs.getInt("provider_id"));
        offering.setSkillId(rs.getInt("skill_id"));
        offering.setTitle(rs.getString("title"));
        offering.setDescription(rs.getString("description"));
        offering.setDurationMinutes(rs.getInt("duration_minutes"));
        try {
            offering.setServiceMode(ServiceMode.valueOf(rs.getString("service_mode")));
        } catch (Exception e) {
            offering.setServiceMode(ServiceMode.ONLINE);
        }
        offering.setServiceRadiusKm(rs.getDouble("service_radius_km"));
        offering.setMaxParticipants(rs.getInt("max_participants"));
        offering.setPrerequisites(rs.getString("prerequisites"));
        offering.setActive(rs.getBoolean("is_active"));
        offering.setCreatedDate(rs.getTimestamp("created_date"));
        offering.setTotalBookings(rs.getInt("total_bookings"));
        offering.setAverageRating(rs.getDouble("average_rating"));
        return offering;
    }
}
