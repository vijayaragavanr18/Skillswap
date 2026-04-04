package com.skillswap.exchange.models.disputes;

import com.skillswap.exchange.enums.DisputeStatus;
import java.sql.Timestamp;

/**
 * Represents a dispute raised for a session.
 */
public class Dispute {
    private int disputeId;
    private int sessionId;
    private int raisedBy;
    private int againstUser;
    private String disputeType;
    private String description;
    private String evidenceUrl;
    private DisputeStatus status;
    private Integer mediatorId;
    private String resolutionNotes;
    private String resolutionAction;
    private Timestamp raisedDate;
    private Timestamp resolvedDate;

    public Dispute() {
        this.status = DisputeStatus.RAISED;
    }

    public int getDisputeId() { return disputeId; }
    public void setDisputeId(int disputeId) { this.disputeId = disputeId; }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public int getRaisedBy() { return raisedBy; }
    public void setRaisedBy(int raisedBy) { this.raisedBy = raisedBy; }

    public int getAgainstUser() { return againstUser; }
    public void setAgainstUser(int againstUser) { this.againstUser = againstUser; }

    public String getDisputeType() { return disputeType; }
    public void setDisputeType(String disputeType) { this.disputeType = disputeType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getEvidenceUrl() { return evidenceUrl; }
    public void setEvidenceUrl(String evidenceUrl) { this.evidenceUrl = evidenceUrl; }

    public DisputeStatus getStatus() { return status; }
    public void setStatus(DisputeStatus status) { this.status = status; }

    public Integer getMediatorId() { return mediatorId; }
    public void setMediatorId(Integer mediatorId) { this.mediatorId = mediatorId; }

    public String getResolutionNotes() { return resolutionNotes; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }

    public String getResolutionAction() { return resolutionAction; }
    public void setResolutionAction(String resolutionAction) { this.resolutionAction = resolutionAction; }

    public Timestamp getRaisedDate() { return raisedDate; }
    public void setRaisedDate(Timestamp raisedDate) { this.raisedDate = raisedDate; }

    public Timestamp getResolvedDate() { return resolvedDate; }
    public void setResolvedDate(Timestamp resolvedDate) { this.resolvedDate = resolvedDate; }

    @Override
    public String toString() {
        return "Dispute [" + disputeId + "] " + status + " - " + disputeType;
    }
}
