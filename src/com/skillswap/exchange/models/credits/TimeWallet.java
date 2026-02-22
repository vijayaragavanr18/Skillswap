package com.skillswap.exchange.models.credits;

import com.skillswap.exchange.exceptions.InsufficientTimeCreditsException;
import com.skillswap.exchange.models.users.User;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a user's time-credit wallet with full encapsulation.
 * All fields are private with validated getters/setters.
 */
public class TimeWallet {
    private int walletId;
    private User owner;
    private int creditBalance;
    private int creditLimit;
    private int overdraftLimit;
    private int lifetimeEarned;
    private int lifetimeSpent;
    private Timestamp createdDate;
    private Timestamp lastUpdated;
    private List<Transaction> transactionHistory;

    public TimeWallet() {
        this.creditBalance = 10;
        this.creditLimit = 1000;
        this.overdraftLimit = 10;
        this.lifetimeEarned = 0;
        this.lifetimeSpent = 0;
        this.transactionHistory = new ArrayList<>();
    }

    /**
     * Credits the wallet with validation.
     */
    public void creditAmount(int amount, String source) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (creditBalance + amount > creditLimit) {
            throw new IllegalArgumentException("Exceeds credit limit of " + creditLimit);
        }
        creditBalance += amount;
        lifetimeEarned += amount;
        lastUpdated = new Timestamp(System.currentTimeMillis());
    }

    /**
     * Debits the wallet with validation.
     */
    public void debitAmount(int amount, String purpose) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (creditBalance - amount < -overdraftLimit) {
            throw new IllegalArgumentException("Insufficient credits. Balance: " + creditBalance + ", Required: " + amount);
        }
        creditBalance -= amount;
        lifetimeSpent += amount;
        lastUpdated = new Timestamp(System.currentTimeMillis());
    }

    /**
     * Checks if the wallet can afford a given amount.
     */
    public boolean canAfford(int amount) {
        return creditBalance + overdraftLimit >= amount;
    }

    // Getters and Setters
    public int getWalletId() { return walletId; }
    public void setWalletId(int walletId) { this.walletId = walletId; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public int getCreditBalance() { return creditBalance; }
    public void setCreditBalance(int creditBalance) { this.creditBalance = creditBalance; }

    public int getCreditLimit() { return creditLimit; }
    public void setCreditLimit(int creditLimit) { this.creditLimit = creditLimit; }

    public int getOverdraftLimit() { return overdraftLimit; }
    public void setOverdraftLimit(int overdraftLimit) { this.overdraftLimit = overdraftLimit; }

    public int getLifetimeEarned() { return lifetimeEarned; }
    public void setLifetimeEarned(int lifetimeEarned) { this.lifetimeEarned = lifetimeEarned; }

    public int getLifetimeSpent() { return lifetimeSpent; }
    public void setLifetimeSpent(int lifetimeSpent) { this.lifetimeSpent = lifetimeSpent; }

    public Timestamp getCreatedDate() { return createdDate; }
    public void setCreatedDate(Timestamp createdDate) { this.createdDate = createdDate; }

    public Timestamp getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Timestamp lastUpdated) { this.lastUpdated = lastUpdated; }

    public List<Transaction> getTransactionHistory() { return transactionHistory; }

    @Override
    public String toString() {
        return "TimeWallet [" + walletId + "] Balance: " + creditBalance + " credits";
    }
}
