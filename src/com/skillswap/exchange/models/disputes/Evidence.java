package com.skillswap.exchange.models.disputes;

import java.sql.Timestamp;

/**
 * Represents evidence submitted for a dispute.
 */
public class Evidence {
    private int evidenceId;
    private int disputeId;
    private int submittedBy;
    private String evidenceType;
    private String evidenceUrl;
    private String description;
    private Timestamp submittedDate;

    public int getEvidenceId() { return evidenceId; }
    public void setEvidenceId(int evidenceId) { this.evidenceId = evidenceId; }

    public int getDisputeId() { return disputeId; }
    public void setDisputeId(int disputeId) { this.disputeId = disputeId; }

    public int getSubmittedBy() { return submittedBy; }
    public void setSubmittedBy(int submittedBy) { this.submittedBy = submittedBy; }

    public String getEvidenceType() { return evidenceType; }
    public void setEvidenceType(String evidenceType) { this.evidenceType = evidenceType; }

    public String getEvidenceUrl() { return evidenceUrl; }
    public void setEvidenceUrl(String evidenceUrl) { this.evidenceUrl = evidenceUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Timestamp getSubmittedDate() { return submittedDate; }
    public void setSubmittedDate(Timestamp submittedDate) { this.submittedDate = submittedDate; }
}
