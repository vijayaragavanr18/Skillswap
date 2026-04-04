package com.skillswap.exchange.models.verification;

import java.sql.Timestamp;

/**
 * Represents an endorsement of a user's skill by another user.
 */
public class Endorsement {
    private int endorsementId;
    private int userSkillId;
    private int endorserId;
    private String comment;
    private Timestamp endorsementDate;

    public int getEndorsementId() { return endorsementId; }
    public void setEndorsementId(int endorsementId) { this.endorsementId = endorsementId; }

    public int getUserSkillId() { return userSkillId; }
    public void setUserSkillId(int userSkillId) { this.userSkillId = userSkillId; }

    public int getEndorserId() { return endorserId; }
    public void setEndorserId(int endorserId) { this.endorserId = endorserId; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Timestamp getEndorsementDate() { return endorsementDate; }
    public void setEndorsementDate(Timestamp endorsementDate) { this.endorsementDate = endorsementDate; }
}
