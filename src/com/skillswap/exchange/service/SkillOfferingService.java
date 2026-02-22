package com.skillswap.exchange.service;

import com.skillswap.exchange.dao.impl.SkillOfferingDAOImpl;
import com.skillswap.exchange.enums.ServiceMode;
import com.skillswap.exchange.models.offerings.SkillOffering;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for managing skill offerings.
 */
public class SkillOfferingService {
    private SkillOfferingDAOImpl offeringDAO;

    public SkillOfferingService() {
        this.offeringDAO = new SkillOfferingDAOImpl();
    }

    public SkillOffering createOffering(int providerId, int skillId, String title, String description,
                                        int durationMinutes, String serviceMode, int maxParticipants,
                                        String prerequisites) throws SQLException {
        SkillOffering offering = new SkillOffering();
        offering.setProviderId(providerId);
        offering.setSkillId(skillId);
        offering.setTitle(title);
        offering.setDescription(description);
        offering.setDurationMinutes(durationMinutes);
        try {
            offering.setServiceMode(ServiceMode.valueOf(serviceMode.toUpperCase()));
        } catch (Exception e) {
            offering.setServiceMode(ServiceMode.ONLINE);
        }
        offering.setMaxParticipants(maxParticipants > 0 ? maxParticipants : 1);
        offering.setPrerequisites(prerequisites);
        offering.setActive(true);

        return offeringDAO.createOffering(offering);
    }

    public SkillOffering getOfferingById(int offeringId) throws SQLException {
        return offeringDAO.getOfferingById(offeringId);
    }

    public List<SkillOffering> getOfferingsByProvider(int providerId) throws SQLException {
        return offeringDAO.getOfferingsByProvider(providerId);
    }

    public List<SkillOffering> getOfferingsByCategory(String category) throws SQLException {
        return offeringDAO.getOfferingsBySkillCategory(category);
    }

    public List<SkillOffering> getAllActiveOfferings() throws SQLException {
        return offeringDAO.getAllActiveOfferings();
    }

    public void deactivateOffering(int offeringId) throws SQLException {
        offeringDAO.deleteOffering(offeringId);
    }

    /**
     * Returns all available skills from the skills table.
     */
    public List<String[]> getAllSkills() {
        List<String[]> skills = new ArrayList<>();
        String sql = "SELECT skill_id, skill_name, skill_category, description FROM skills WHERE is_active = true ORDER BY skill_category, skill_name";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    skills.add(new String[]{
                        String.valueOf(rs.getInt("skill_id")),
                        rs.getString("skill_name"),
                        rs.getString("skill_category"),
                        rs.getString("description")
                    });
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to fetch skills", e);
        }
        return skills;
    }

    /**
     * Adds a skill to a user's profile.
     */
    public void addUserSkill(int userId, int skillId, String skillLevel, int experienceHours,
                             double yearsOfExperience) throws SQLException {
        String sql = "INSERT INTO user_skills (user_id, skill_id, skill_level, experience_hours, years_of_experience) " +
                     "VALUES (?, ?, ?, ?, ?) ON CONFLICT (user_id, skill_id) DO UPDATE SET " +
                     "skill_level = EXCLUDED.skill_level, experience_hours = EXCLUDED.experience_hours";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, skillId);
            pstmt.setString(3, skillLevel);
            pstmt.setInt(4, experienceHours);
            pstmt.setDouble(5, yearsOfExperience);
            pstmt.executeUpdate();
            LoggerUtil.info("Skill " + skillId + " added for user " + userId);
        }
    }

    /**
     * Gets all skills for a user.
     */
    public List<String[]> getUserSkills(int userId) {
        List<String[]> skills = new ArrayList<>();
        String sql = "SELECT us.user_skill_id, s.skill_name, s.skill_category, us.skill_level, us.experience_hours " +
                     "FROM user_skills us JOIN skills s ON us.skill_id = s.skill_id WHERE us.user_id = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    skills.add(new String[]{
                        String.valueOf(rs.getInt("user_skill_id")),
                        rs.getString("skill_name"),
                        rs.getString("skill_category"),
                        rs.getString("skill_level"),
                        String.valueOf(rs.getInt("experience_hours"))
                    });
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to fetch user skills for user " + userId, e);
        }
        return skills;
    }
}
