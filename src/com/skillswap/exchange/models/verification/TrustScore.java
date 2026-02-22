package com.skillswap.exchange.models.verification;

import java.sql.Timestamp;

/**
 * Represents a user's trust score with all calculation factors.
 */
public class TrustScore {
    private int scoreId;
    private int userId;
    private int overallScore;
    private double completionRate;
    private double averageRating;
    private int endorsementCount;
    private int disputeCount;
    private int monthsActive;
    private Timestamp lastCalculated;

    public TrustScore() {
        this.overallScore = 50;
    }

    public int getScoreId() { return scoreId; }
    public void setScoreId(int scoreId) { this.scoreId = scoreId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getOverallScore() { return overallScore; }
    public void setOverallScore(int overallScore) { this.overallScore = Math.max(0, Math.min(100, overallScore)); }

    public double getCompletionRate() { return completionRate; }
    public void setCompletionRate(double completionRate) { this.completionRate = completionRate; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public int getEndorsementCount() { return endorsementCount; }
    public void setEndorsementCount(int endorsementCount) { this.endorsementCount = endorsementCount; }

    public int getDisputeCount() { return disputeCount; }
    public void setDisputeCount(int disputeCount) { this.disputeCount = disputeCount; }

    public int getMonthsActive() { return monthsActive; }
    public void setMonthsActive(int monthsActive) { this.monthsActive = monthsActive; }

    public Timestamp getLastCalculated() { return lastCalculated; }
    public void setLastCalculated(Timestamp lastCalculated) { this.lastCalculated = lastCalculated; }

    @Override
    public String toString() {
        return "Trust Score: " + overallScore + "/100";
    }
}
