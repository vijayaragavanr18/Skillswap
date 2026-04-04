package com.skillswap.exchange.models.exchange;

import com.skillswap.exchange.enums.ExchangeType;
import java.sql.Timestamp;

/**
 * Abstract base class for all exchange types.
 */
public abstract class Exchange {
    protected int exchangeId;
    protected int initiatorId;
    protected int receiverId;
    protected ExchangeType exchangeType;
    protected String status;
    protected Timestamp createdDate;
    protected Timestamp completedDate;
    protected int creditsInvolved;

    /**
     * Initiates the exchange process.
     */
    public abstract void initiateExchange();

    /**
     * Completes the exchange and processes credits.
     */
    public abstract void completeExchange();

    /**
     * Calculates the time credits for this exchange.
     */
    public abstract int calculateTimeCredits();

    // Getters and Setters
    public int getExchangeId() { return exchangeId; }
    public void setExchangeId(int exchangeId) { this.exchangeId = exchangeId; }

    public int getInitiatorId() { return initiatorId; }
    public void setInitiatorId(int initiatorId) { this.initiatorId = initiatorId; }

    public int getReceiverId() { return receiverId; }
    public void setReceiverId(int receiverId) { this.receiverId = receiverId; }

    public ExchangeType getExchangeType() { return exchangeType; }
    public void setExchangeType(ExchangeType exchangeType) { this.exchangeType = exchangeType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedDate() { return createdDate; }
    public void setCreatedDate(Timestamp createdDate) { this.createdDate = createdDate; }

    public Timestamp getCompletedDate() { return completedDate; }
    public void setCompletedDate(Timestamp completedDate) { this.completedDate = completedDate; }

    public int getCreditsInvolved() { return creditsInvolved; }
    public void setCreditsInvolved(int creditsInvolved) { this.creditsInvolved = creditsInvolved; }
}
