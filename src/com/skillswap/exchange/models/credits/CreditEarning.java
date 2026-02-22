package com.skillswap.exchange.models.credits;

import com.skillswap.exchange.enums.TransactionType;

/**
 * Transaction representing credits earned from providing a service.
 */
public class CreditEarning extends Transaction {
    private String source;

    public CreditEarning() {
        this.transactionType = TransactionType.EARNING;
    }

    public CreditEarning(int walletId, int amount, String source) {
        this.transactionType = TransactionType.EARNING;
        this.walletId = walletId;
        this.amount = amount;
        this.source = source;
        this.description = "Earned " + amount + " credits from " + source;
    }

    @Override
    public void execute() {
        // Implemented by service layer with JDBC
    }

    @Override
    public void rollback() {
        // Reverse earning
    }

    @Override
    public String getTransactionDescription() {
        return "Earned " + amount + " credits from: " + source;
    }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
