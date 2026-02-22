package com.skillswap.exchange.service;

import com.skillswap.exchange.dao.impl.UserDAOImpl;
import com.skillswap.exchange.exceptions.UserNotFoundException;
import com.skillswap.exchange.models.credits.TimeWallet;
import com.skillswap.exchange.models.users.*;
import com.skillswap.exchange.util.*;

import java.sql.*;
import java.util.List;

/**
 * Service layer for user management operations.
 */
public class UserService {
    private UserDAOImpl userDAO;

    public UserService() {
        this.userDAO = new UserDAOImpl();
    }

    /**
     * Registers a new user with input validation.
     */
    public CommunityMember registerUser(String fullName, String username, String email, String password,
                                         String phone, String city, String bio) throws Exception {
        // Validate inputs
        if (!ValidationUtil.isValidUsername(username)) {
            throw new IllegalArgumentException("Invalid username. Use 3-20 alphanumeric characters.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 8 characters with 1 uppercase and 1 digit.");
        }

        // Check for existing user
        if (userDAO.getUserByUsername(username) != null) {
            throw new IllegalArgumentException("Username already taken.");
        }
        if (userDAO.getUserByEmail(email) != null) {
            throw new IllegalArgumentException("Email already registered.");
        }

        // Create community member
        CommunityMember user = new CommunityMember();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(ValidationUtil.hashPassword(password));
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setCity(city);
        user.setBio(bio);

        // Save to database
        User savedUser = userDAO.createUser(user);
        user.setUserId(savedUser.getUserId());

        // Create wallet
        createWalletForUser(user.getUserId());

        // Create trust score record
        createTrustScoreForUser(user.getUserId());

        // Create analytics record
        createAnalyticsForUser(user.getUserId());

        LoggerUtil.info("User registered successfully: " + username);
        return user;
    }

    /**
     * Authenticates a user by username/email and password.
     */
    public CommunityMember loginUser(String identifier, String password) throws Exception {
        User user = userDAO.getUserByUsername(identifier);
        if (user == null) {
            user = userDAO.getUserByEmail(identifier);
        }
        if (user == null) {
            throw new UserNotFoundException("User not found: " + identifier);
        }
        if (!ValidationUtil.verifyPassword(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Incorrect password.");
        }
        if (!user.isActive()) {
            throw new IllegalArgumentException("Account is deactivated.");
        }

        // Update last login
        user.setLastLogin(new Timestamp(System.currentTimeMillis()));
        userDAO.updateUser(user);

        // Load wallet
        loadWallet(user);

        // Load trust score
        loadTrustScore(user);

        LoggerUtil.info("User logged in: " + identifier);
        return (CommunityMember) user;
    }

    public User getUserById(int userId) throws Exception {
        User user = userDAO.getUserById(userId);
        if (user == null) throw new UserNotFoundException(userId);
        loadWallet(user);
        loadTrustScore(user);
        return user;
    }

    public User getUserByUsername(String username) throws Exception {
        return userDAO.getUserByUsername(username);
    }

    public List<User> getAllUsers() throws SQLException {
        return userDAO.getAllUsers();
    }

    public List<User> searchUsers(String category, String location) throws SQLException {
        return userDAO.searchUser(category, location);
    }

    public void updateUser(User user) throws SQLException {
        userDAO.updateUser(user);
    }

    // ===== Private helper methods =====

    private void createWalletForUser(int userId) {
        String sql = "INSERT INTO time_wallets (user_id, credit_balance, credit_limit, overdraft_limit) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                pstmt.setInt(2, ConfigReader.getInt("initial.credits", 10));
                pstmt.setInt(3, ConfigReader.getInt("max.credit.limit", 1000));
                pstmt.setInt(4, ConfigReader.getInt("overdraft.limit", 10));
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to create wallet for user " + userId, e);
        }
    }

    private void createTrustScoreForUser(int userId) {
        String sql = "INSERT INTO trust_scores (user_id, overall_score) VALUES (?, 50)";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to create trust score for user " + userId, e);
        }
    }

    private void createAnalyticsForUser(int userId) {
        String sql = "INSERT INTO user_analytics (user_id) VALUES (?)";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to create analytics for user " + userId, e);
        }
    }

    private void loadWallet(User user) {
        String sql = "SELECT * FROM time_wallets WHERE user_id = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, user.getUserId());
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    TimeWallet wallet = new TimeWallet();
                    wallet.setWalletId(rs.getInt("wallet_id"));
                    wallet.setOwner(user);
                    wallet.setCreditBalance(rs.getInt("credit_balance"));
                    wallet.setCreditLimit(rs.getInt("credit_limit"));
                    wallet.setOverdraftLimit(rs.getInt("overdraft_limit"));
                    wallet.setLifetimeEarned(rs.getInt("lifetime_earned"));
                    wallet.setLifetimeSpent(rs.getInt("lifetime_spent"));
                    wallet.setCreatedDate(rs.getTimestamp("created_date"));
                    wallet.setLastUpdated(rs.getTimestamp("last_updated"));
                    user.setWallet(wallet);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to load wallet for user " + user.getUserId(), e);
        }
    }

    private void loadTrustScore(User user) {
        String sql = "SELECT overall_score, completion_rate, average_rating, endorsement_count, dispute_count, months_active FROM trust_scores WHERE user_id = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, user.getUserId());
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    user.setTrustScore(rs.getInt("overall_score"));
                    user.setCompletionRate(rs.getDouble("completion_rate"));
                    user.setAverageRating(rs.getDouble("average_rating"));
                    user.setEndorsementCount(rs.getInt("endorsement_count"));
                    user.setDisputeCount(rs.getInt("dispute_count"));
                    user.setMonthsActive(rs.getInt("months_active"));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to load trust score for user " + user.getUserId(), e);
        }
    }
}
