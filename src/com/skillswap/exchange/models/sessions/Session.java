package com.skillswap.exchange.models.sessions;

import com.skillswap.exchange.enums.SessionStatus;
import java.sql.Timestamp;

/**
 * Represents a skill-sharing session between a provider and receiver.
 */
public class Session {
    private int sessionId;
    private int bookingId;
    private int providerId;
    private int receiverId;
    private int skillId;
    private Timestamp scheduledTime;
    private Timestamp actualStartTime;
    private Timestamp actualEndTime;
    private int durationMinutes;
    private SessionStatus status;
    private String sessionNotes;
    private boolean providerAttended;
    private boolean receiverAttended;
    private int creditsTransferred;
    private Timestamp completionTimestamp;

    public Session() {
        this.status = SessionStatus.SCHEDULED;
    }

    /**
     * Returns the session ID. Declared final to prevent override.
     */
    public final int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getProviderId() { return providerId; }
    public void setProviderId(int providerId) { this.providerId = providerId; }

    public int getReceiverId() { return receiverId; }
    public void setReceiverId(int receiverId) { this.receiverId = receiverId; }

    public int getSkillId() { return skillId; }
    public void setSkillId(int skillId) { this.skillId = skillId; }

    public Timestamp getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(Timestamp scheduledTime) { this.scheduledTime = scheduledTime; }

    public Timestamp getActualStartTime() { return actualStartTime; }
    public void setActualStartTime(Timestamp actualStartTime) { this.actualStartTime = actualStartTime; }

    public Timestamp getActualEndTime() { return actualEndTime; }
    public void setActualEndTime(Timestamp actualEndTime) { this.actualEndTime = actualEndTime; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public SessionStatus getStatus() { return status; }
    public void setStatus(SessionStatus status) { this.status = status; }

    public String getSessionNotes() { return sessionNotes; }
    public void setSessionNotes(String sessionNotes) { this.sessionNotes = sessionNotes; }

    public boolean isProviderAttended() { return providerAttended; }
    public void setProviderAttended(boolean providerAttended) { this.providerAttended = providerAttended; }

    public boolean isReceiverAttended() { return receiverAttended; }
    public void setReceiverAttended(boolean receiverAttended) { this.receiverAttended = receiverAttended; }

    public int getCreditsTransferred() { return creditsTransferred; }
    public void setCreditsTransferred(int creditsTransferred) { this.creditsTransferred = creditsTransferred; }

    public Timestamp getCompletionTimestamp() { return completionTimestamp; }
    public void setCompletionTimestamp(Timestamp completionTimestamp) { this.completionTimestamp = completionTimestamp; }

    // Alias methods for service layer compatibility
    public int getSeekerId() { return receiverId; }
    public void setSeekerId(int seekerId) { this.receiverId = seekerId; }
    public Timestamp getStartTime() { return actualStartTime; }
    public void setStartTime(Timestamp startTime) { this.actualStartTime = startTime; }
    public Timestamp getEndTime() { return actualEndTime; }
    public void setEndTime(Timestamp endTime) { this.actualEndTime = endTime; }
    public double getCreditsExchanged() { return creditsTransferred; }
    public void setCreditsExchanged(double credits) { this.creditsTransferred = (int) credits; }

    @Override
    public String toString() {
        return "Session [" + sessionId + "] " + status + " (Provider: " + providerId + " -> Receiver: " + receiverId + ")";
    }
}
