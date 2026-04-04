package com.skillswap.exchange.dao.interfaces;

import com.skillswap.exchange.enums.TransactionType;
import com.skillswap.exchange.models.credits.Transaction;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO interface for CRUD operations on transactions.
 */
public interface TransactionDAO {

    void createTransaction(Transaction transaction) throws SQLException;

    Transaction getTransactionById(int transactionId) throws SQLException;

    List<Transaction> getTransactionsByWallet(int walletId) throws SQLException;

    List<Transaction> getTransactionsByType(TransactionType type) throws SQLException;
}
