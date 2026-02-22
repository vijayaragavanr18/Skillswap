package com.skillswap.exchange.models.credits;

import com.skillswap.exchange.enums.TransactionType;

/**
 * Transaction representing credits spent to receive a service.
 */
public class CreditSpending extends Transaction {
    private String purpose;

    public CreditSpending() {
        this.transactionType = TransactionType.SPENDING;
    }

    public CreditSpending(int walletId, int amount, String purpose) {
        this.transactionType = TransactionType.SPENDING;
        this.walletId = walletId;
        this.amount = amount;
        this.purpose = purpose;
        this.description = "Spent " + amount + " credits on " + purpose;
    }

    @Override
    public void execute() {
        // Implemented by service layer with JDBC
    }

    @Override
    public void rollback() {
        // Reverse spending
    }

    @Override
    public String getTransactionDescription() {
        return "Spent " + amount + " credits on: " + purpose;
    }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
}
