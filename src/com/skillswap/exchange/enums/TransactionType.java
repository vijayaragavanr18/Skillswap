package com.skillswap.exchange.enums;

/**
 * Types of credit transactions.
 */
public enum TransactionType {
    EARNING("Earning", "+", "Credits earned from providing a service"),
    SPENDING("Spending", "-", "Credits spent on receiving a service"),
    TRANSFER("Transfer", "\u21C4", "Credits transferred between users"),
    REFUND("Refund", "\u21A9", "Credits refunded from a cancelled session"),
    PENALTY("Penalty", "\u26A0", "Credits deducted as penalty"),
    BONUS("Bonus", "\u2B50", "Bonus credits awarded");

    private final String displayName;
    private final String symbol;
    private final String description;

    TransactionType(String displayName, String symbol, String description) {
        this.displayName = displayName;
        this.symbol = symbol;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getSymbol() { return symbol; }
    public String getDescription() { return description; }

    public boolean isCredit() {
        return this == EARNING || this == REFUND || this == BONUS;
    }

    public boolean isDebit() {
        return this == SPENDING || this == PENALTY;
    }

    @Override
    public String toString() {
        return symbol + " " + displayName;
    }
}
