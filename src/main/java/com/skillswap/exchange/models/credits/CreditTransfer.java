package com.skillswap.exchange.models.credits;

import com.skillswap.exchange.enums.TransactionType;

/**
 * Transaction representing a credit transfer between two users.
 */
public class CreditTransfer extends Transaction {
    private int senderWalletId;
    private int recipientWalletId;
    private String reason;

    public CreditTransfer() {
        this.transactionType = TransactionType.TRANSFER;
    }

    public CreditTransfer(int senderWalletId, int recipientWalletId, int amount, String reason) {
        this.transactionType = TransactionType.TRANSFER;
        this.senderWalletId = senderWalletId;
        this.recipientWalletId = recipientWalletId;
        this.amount = amount;
        this.reason = reason;
        this.description = "Transferred " + amount + " credits: " + reason;
    }

    @Override
    public void execute() {
        // Implemented by service layer with JDBC transactions
    }

    @Override
    public void rollback() {
        // Reverse transfer
    }

    @Override
    public String getTransactionDescription() {
        return "Transferred " + amount + " credits: " + reason;
    }

    public int getSenderWalletId() { return senderWalletId; }
    public void setSenderWalletId(int senderWalletId) { this.senderWalletId = senderWalletId; }

    public int getRecipientWalletId() { return recipientWalletId; }
    public void setRecipientWalletId(int recipientWalletId) { this.recipientWalletId = recipientWalletId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
