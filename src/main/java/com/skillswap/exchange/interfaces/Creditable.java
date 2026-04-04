package com.skillswap.exchange.interfaces;

/**
 * Defines the contract for entities with a time-credit wallet.
 */
public interface Creditable {
    void earnCredits(int amount, String source);
    void spendCredits(int amount, String purpose);
    int getBalance();
    boolean hasMinimumBalance(int required);
}
