package com.skillswap.exchange.models.credits;

import com.skillswap.exchange.enums.TransactionType;
import java.sql.Timestamp;

/**
 * Abstract base class for all credit transactions.
 */
public abstract class Transaction {
    protected int transactionId;
    protected int walletId;
    protected TransactionType transactionType;
    protected int amount;
    protected int balanceBefore;
    protected int balanceAfter;
    protected Integer relatedSessionId;
    protected Integer relatedUserId;
    protected String description;
    protected Timestamp timestamp;

    /**
     * Executes the transaction.
     */
    public abstract void execute();

    /**
     * Rolls back the transaction.
     */
    public abstract void rollback();

    /**
     * Returns a human-readable description of the transaction.
     */
    public abstract String getTransactionDescription();

    // Getters and Setters
    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public int getWalletId() { return walletId; }
    public void setWalletId(int walletId) { this.walletId = walletId; }

    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }

    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount = amount; }

    public int getBalanceBefore() { return balanceBefore; }
    public void setBalanceBefore(int balanceBefore) { this.balanceBefore = balanceBefore; }

    public int getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(int balanceAfter) { this.balanceAfter = balanceAfter; }

    public Integer getRelatedSessionId() { return relatedSessionId; }
    public void setRelatedSessionId(Integer relatedSessionId) { this.relatedSessionId = relatedSessionId; }

    public Integer getRelatedUserId() { return relatedUserId; }
    public void setRelatedUserId(Integer relatedUserId) { this.relatedUserId = relatedUserId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return transactionType.getSymbol() + " " + amount + " credits - " + description;
    }
}
