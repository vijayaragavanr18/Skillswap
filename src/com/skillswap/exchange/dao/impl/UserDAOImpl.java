package com.skillswap.exchange.dao.impl;

import com.skillswap.exchange.dao.interfaces.UserDAO;
import com.skillswap.exchange.models.users.*;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of UserDAO with full CRUD and search overloading.
 */
public class UserDAOImpl implements UserDAO {
    private Connection connection;

    public UserDAOImpl() {
        this.connection = DBConnection.getInstance().getConnection();
    }

    @Override
    public User createUser(User user) throws SQLException {
        String sql = "INSERT INTO users (username, email, password_hash, full_name, phone, address, city, pincode, latitude, longitude, user_type, bio) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING user_id";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPasswordHash());
            pstmt.setString(4, user.getFullName());
            pstmt.setString(5, user.getPhone());
            pstmt.setString(6, user.getAddress());
            pstmt.setString(7, user.getCity());
            pstmt.setString(8, user.getPincode());
            pstmt.setDouble(9, user.getLatitude());
            pstmt.setDouble(10, user.getLongitude());
            pstmt.setString(11, user.getUserType());
            pstmt.setString(12, user.getBio());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                user.setUserId(rs.getInt("user_id"));
            }
            LoggerUtil.info("User created: " + user.getUsername() + " (ID: " + user.getUserId() + ")");
            return user;
        }
    }

    @Override
    public User getUserById(int userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
        }
    }

    @Override
    public User getUserByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
        }
    }

    @Override
    public User getUserByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
        }
    }

    @Override
    public List<User> getAllUsers() throws SQLException {
        String sql = "SELECT * FROM users WHERE is_active = true ORDER BY user_id";
        List<User> users = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    @Override
    public void updateUser(User user) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, phone = ?, address = ?, city = ?, pincode = ?, " +
                     "latitude = ?, longitude = ?, bio = ?, is_active = ?, is_verified = ?, last_login = ? " +
                     "WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getFullName());
            pstmt.setString(2, user.getPhone());
            pstmt.setString(3, user.getAddress());
            pstmt.setString(4, user.getCity());
            pstmt.setString(5, user.getPincode());
            pstmt.setDouble(6, user.getLatitude());
            pstmt.setDouble(7, user.getLongitude());
            pstmt.setString(8, user.getBio());
            pstmt.setBoolean(9, user.isActive());
            pstmt.setBoolean(10, user.isVerified());
            pstmt.setTimestamp(11, user.getLastLogin());
            pstmt.setInt(12, user.getUserId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void deleteUser(int userId) throws SQLException {
        String sql = "UPDATE users SET is_active = false WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
        }
    }

    // Method overloading: search by ID
    @Override
    public User searchUser(int userId) throws SQLException {
        return getUserById(userId);
    }

    // Method overloading: search by username
    @Override
    public User searchUser(String username) throws SQLException {
        return getUserByUsername(username);
    }

    // Method overloading: search by category and location
    @Override
    public List<User> searchUser(String skillCategory, String location) throws SQLException {
        String sql = "SELECT DISTINCT u.* FROM users u " +
                     "JOIN user_skills us ON u.user_id = us.user_id " +
                     "JOIN skills s ON us.skill_id = s.skill_id " +
                     "WHERE s.skill_category = ? AND u.city ILIKE ? AND u.is_active = true";
        List<User> users = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, skillCategory);
            pstmt.setString(2, "%" + location + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    /**
     * Maps a ResultSet row to a User object using the factory pattern.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        String userType = rs.getString("user_type");
        User user;
        switch (userType) {
            case "PROVIDER":
                user = new SkillProvider();
                break;
            case "SEEKER":
                user = new SkillSeeker();
                break;
            case "MEDIATOR":
                user = new Mediator();
                break;
            default:
                user = new CommunityMember();
                break;
        }
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setPhone(rs.getString("phone"));
        user.setAddress(rs.getString("address"));
        user.setCity(rs.getString("city"));
        user.setPincode(rs.getString("pincode"));
        user.setLatitude(rs.getDouble("latitude"));
        user.setLongitude(rs.getDouble("longitude"));
        user.setUserType(rs.getString("user_type"));
        user.setBio(rs.getString("bio"));
        user.setProfilePhotoUrl(rs.getString("profile_photo_url"));
        user.setActive(rs.getBoolean("is_active"));
        user.setVerified(rs.getBoolean("is_verified"));
        user.setRegistrationDate(rs.getTimestamp("registration_date"));
        user.setLastLogin(rs.getTimestamp("last_login"));
        return user;
    }
}
