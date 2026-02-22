package com.skillswap.exchange.models.disputes;

import java.sql.Timestamp;

/**
 * Represents a resolution for a dispute.
 */
public class Resolution {
    private int resolutionId;
    private int disputeId;
    private int mediatorId;
    private String resolutionAction;
    private String notes;
    private int creditsRefunded;
    private Timestamp resolvedDate;

    public int getResolutionId() { return resolutionId; }
    public void setResolutionId(int resolutionId) { this.resolutionId = resolutionId; }

    public int getDisputeId() { return disputeId; }
    public void setDisputeId(int disputeId) { this.disputeId = disputeId; }

    public int getMediatorId() { return mediatorId; }
    public void setMediatorId(int mediatorId) { this.mediatorId = mediatorId; }

    public String getResolutionAction() { return resolutionAction; }
    public void setResolutionAction(String resolutionAction) { this.resolutionAction = resolutionAction; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public int getCreditsRefunded() { return creditsRefunded; }
    public void setCreditsRefunded(int creditsRefunded) { this.creditsRefunded = creditsRefunded; }

    public Timestamp getResolvedDate() { return resolvedDate; }
    public void setResolvedDate(Timestamp resolvedDate) { this.resolvedDate = resolvedDate; }
}
