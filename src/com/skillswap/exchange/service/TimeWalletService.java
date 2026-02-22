package com.skillswap.exchange.service;

import com.skillswap.exchange.enums.TransactionType;
import com.skillswap.exchange.exceptions.InsufficientTimeCreditsException;
import com.skillswap.exchange.exceptions.TransferFailedException;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing time wallets and credit operations.
 * Uses synchronized methods and JDBC transactions for thread-safe credit transfers.
 */
public class TimeWalletService {

    public TimeWalletService() {
    }

    /**
     * Get wallet balance for a user.
     */
    public double getBalance(int userId) throws SQLException {
        String sql = "SELECT current_balance FROM time_wallets WHERE user_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("current_balance");
            }
        }
        return 0.0;
    }

    /**
     * Get wallet details as a formatted string array.
     * Returns: [currentBalance, totalEarned, totalSpent, lifetimeEarnings].
     */
    public double[] getWalletDetails(int userId) throws SQLException {
        String sql = "SELECT current_balance, total_earned, total_spent, lifetime_earnings FROM time_wallets WHERE user_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new double[]{
                    rs.getDouble("current_balance"),
                    rs.getDouble("total_earned"),
                    rs.getDouble("total_spent"),
                    rs.getDouble("lifetime_earnings")
                };
            }
        }
        return new double[]{0, 0, 0, 0};
    }

    /**
     * Synchronized method: Transfer credits between two users.
     * Uses JDBC transaction management (setAutoCommit, commit, rollback).
     */
    public synchronized void transferCredits(int fromUserId, int toUserId, double amount,
                                              String description) throws TransferFailedException {
        if (amount <= 0) {
            throw new TransferFailedException("Transfer amount must be positive");
        }
        if (fromUserId == toUserId) {
            throw new TransferFailedException("Cannot transfer credits to yourself");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false); // BEGIN TRANSACTION

            LoggerUtil.info("🔒 Starting credit transfer: " + amount + " credits from user " +
                           fromUserId + " to user " + toUserId);

            // 1. Check sender balance
            double senderBalance = 0;
            String balanceSql = "SELECT current_balance FROM time_wallets WHERE user_id = ? FOR UPDATE";
            try (PreparedStatement pstmt = conn.prepareStatement(balanceSql)) {
                pstmt.setInt(1, fromUserId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    senderBalance = rs.getDouble("current_balance");
                } else {
                    throw new TransferFailedException("Sender wallet not found");
                }
            }

            if (senderBalance < amount) {
                throw new TransferFailedException(
                    "Insufficient credits. Balance: " + senderBalance + ", Required: " + amount);
            }

            // 2. Debit sender
            String debitSql = "UPDATE time_wallets SET current_balance = current_balance - ?, " +
                              "total_spent = total_spent + ? WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(debitSql)) {
                pstmt.setDouble(1, amount);
                pstmt.setDouble(2, amount);
                pstmt.setInt(3, fromUserId);
                pstmt.executeUpdate();
            }

            // 3. Credit receiver
            String creditSql = "UPDATE time_wallets SET current_balance = current_balance + ?, " +
                               "total_earned = total_earned + ? WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(creditSql)) {
                pstmt.setDouble(1, amount);
                pstmt.setDouble(2, amount);
                pstmt.setInt(3, toUserId);
                int rows = pstmt.executeUpdate();
                if (rows == 0) {
                    throw new TransferFailedException("Receiver wallet not found");
                }
            }

            // 4. Record debit transaction
            String txnSql = "INSERT INTO transactions (wallet_id, transaction_type, amount, description) " +
                            "VALUES ((SELECT wallet_id FROM time_wallets WHERE user_id = ?), ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(txnSql)) {
                pstmt.setInt(1, fromUserId);
                pstmt.setString(2, TransactionType.TRANSFER.name());
                pstmt.setDouble(3, amount);
                pstmt.setString(4, "Transfer to user #" + toUserId + ": " + description);
                pstmt.executeUpdate();
            }

            // 5. Record credit transaction
            try (PreparedStatement pstmt = conn.prepareStatement(txnSql)) {
                pstmt.setInt(1, toUserId);
                pstmt.setString(2, TransactionType.TRANSFER.name());
                pstmt.setDouble(3, amount);
                pstmt.setString(4, "Transfer from user #" + fromUserId + ": " + description);
                pstmt.executeUpdate();
            }

            conn.commit(); // COMMIT TRANSACTION
            LoggerUtil.info("✅ Transfer complete: " + amount + " credits from user " +
                           fromUserId + " to user " + toUserId);

        } catch (TransferFailedException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { LoggerUtil.error("Rollback failed", ex); }
            }
            throw e;
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { LoggerUtil.error("Rollback failed", ex); }
            }
            throw new TransferFailedException("Transfer failed: " + e.getMessage());
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException e) { LoggerUtil.error("Reset auto-commit failed", e); }
            }
        }
    }

    /**
     * Add bonus credits (e.g., welcome bonus, referral bonus).
     */
    public synchronized void addBonusCredits(int userId, double amount, String reason) throws SQLException {
        Connection conn = DBConnection.getInstance().getConnection();
        conn.setAutoCommit(false);
        try {
            String sql = "UPDATE time_wallets SET current_balance = current_balance + ?, " +
                         "total_earned = total_earned + ? WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setDouble(1, amount);
                pstmt.setDouble(2, amount);
                pstmt.setInt(3, userId);
                pstmt.executeUpdate();
            }

            String txnSql = "INSERT INTO transactions (wallet_id, transaction_type, amount, description) " +
                            "VALUES ((SELECT wallet_id FROM time_wallets WHERE user_id = ?), ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(txnSql)) {
                pstmt.setInt(1, userId);
                pstmt.setString(2, TransactionType.BONUS.name());
                pstmt.setDouble(3, amount);
                pstmt.setString(4, "Bonus: " + reason);
                pstmt.executeUpdate();
            }

            conn.commit();
            LoggerUtil.info("Bonus credits added: " + amount + " to user " + userId + " (" + reason + ")");
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    /**
     * Get transaction history for a user.
     */
    public List<String[]> getTransactionHistory(int userId) {
        List<String[]> history = new ArrayList<>();
        String sql = "SELECT t.transaction_id, t.transaction_type, t.amount, t.description, t.transaction_date " +
                     "FROM transactions t JOIN time_wallets w ON t.wallet_id = w.wallet_id " +
                     "WHERE w.user_id = ? ORDER BY t.transaction_date DESC LIMIT 20";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    history.add(new String[]{
                        String.valueOf(rs.getInt("transaction_id")),
                        rs.getString("transaction_type"),
                        String.valueOf(rs.getDouble("amount")),
                        rs.getString("description"),
                        rs.getTimestamp("transaction_date").toString()
                    });
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to get transaction history for user " + userId, e);
        }
        return history;
    }
}
