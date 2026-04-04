package com.skillswap.exchange.dao.impl;

import com.skillswap.exchange.dao.interfaces.TransactionDAO;
import com.skillswap.exchange.enums.TransactionType;
import com.skillswap.exchange.models.credits.CreditEarning;
import com.skillswap.exchange.models.credits.CreditSpending;
import com.skillswap.exchange.models.credits.CreditTransfer;
import com.skillswap.exchange.models.credits.Transaction;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of TransactionDAO with full CRUD operations.
 * Maps ResultSet rows to CreditEarning, CreditSpending, or CreditTransfer
 * based on the transaction_type column.
 */
public class TransactionDAOImpl implements TransactionDAO {
    private Connection connection;

    public TransactionDAOImpl() {
        this.connection = DBConnection.getInstance().getConnection();
    }

    @Override
    public void createTransaction(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (wallet_id, transaction_type, amount, balance_before, " +
                     "balance_after, related_session_id, related_user_id, description, transaction_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW()) RETURNING transaction_id";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, transaction.getWalletId());
            pstmt.setString(2, transaction.getTransactionType().name());
            pstmt.setInt(3, transaction.getAmount());
            pstmt.setInt(4, transaction.getBalanceBefore());
            pstmt.setInt(5, transaction.getBalanceAfter());
            if (transaction.getRelatedSessionId() != null) {
                pstmt.setInt(6, transaction.getRelatedSessionId());
            } else {
                pstmt.setNull(6, Types.INTEGER);
            }
            if (transaction.getRelatedUserId() != null) {
                pstmt.setInt(7, transaction.getRelatedUserId());
            } else {
                pstmt.setNull(7, Types.INTEGER);
            }
            pstmt.setString(8, transaction.getDescription());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                transaction.setTransactionId(rs.getInt("transaction_id"));
            }
            LoggerUtil.info("Transaction created: ID " + transaction.getTransactionId()
                    + " (" + transaction.getTransactionType() + " " + transaction.getAmount() + " credits)");
        }
    }

    @Override
    public Transaction getTransactionById(int transactionId) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE transaction_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, transactionId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
            return null;
        }
    }

    @Override
    public List<Transaction> getTransactionsByWallet(int walletId) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE wallet_id = ? ORDER BY transaction_date DESC";
        List<Transaction> transactions = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, walletId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                transactions.add(mapResultSet(rs));
            }
        }
        return transactions;
    }

    @Override
    public List<Transaction> getTransactionsByType(TransactionType type) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE transaction_type = ? ORDER BY transaction_date DESC";
        List<Transaction> transactions = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, type.name());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                transactions.add(mapResultSet(rs));
            }
        }
        return transactions;
    }

    /**
     * Maps a ResultSet row to the appropriate Transaction subclass
     * (CreditEarning, CreditSpending, or CreditTransfer) based on transaction_type.
     */
    private Transaction mapResultSet(ResultSet rs) throws SQLException {
        String typeStr = rs.getString("transaction_type");
        TransactionType type;
        try {
            type = TransactionType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            type = TransactionType.EARNING;
        }

        Transaction transaction;
        switch (type) {
            case EARNING:
            case REFUND:
            case BONUS:
                CreditEarning earning = new CreditEarning();
                earning.setSource(rs.getString("description"));
                transaction = earning;
                break;
            case SPENDING:
            case PENALTY:
                CreditSpending spending = new CreditSpending();
                spending.setPurpose(rs.getString("description"));
                transaction = spending;
                break;
            case TRANSFER:
                CreditTransfer transfer = new CreditTransfer();
                transfer.setReason(rs.getString("description"));
                transaction = transfer;
                break;
            default:
                CreditEarning defaultEarning = new CreditEarning();
                defaultEarning.setSource(rs.getString("description"));
                transaction = defaultEarning;
                break;
        }

        transaction.setTransactionId(rs.getInt("transaction_id"));
        transaction.setWalletId(rs.getInt("wallet_id"));
        transaction.setTransactionType(type);
        transaction.setAmount(rs.getInt("amount"));
        transaction.setBalanceBefore(rs.getInt("balance_before"));
        transaction.setBalanceAfter(rs.getInt("balance_after"));

        int relatedSessionId = rs.getInt("related_session_id");
        if (!rs.wasNull()) {
            transaction.setRelatedSessionId(relatedSessionId);
        }
        int relatedUserId = rs.getInt("related_user_id");
        if (!rs.wasNull()) {
            transaction.setRelatedUserId(relatedUserId);
        }

        transaction.setDescription(rs.getString("description"));
        transaction.setTimestamp(rs.getTimestamp("transaction_date"));
        return transaction;
    }
}
