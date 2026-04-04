package com.skillswap.exchange.models.verification;

/**
 * Represents a badge awarded to a user for achievements.
 */
public class Badge {
    private int badgeId;
    private String badgeName;
    private String badgeDescription;
    private String badgeIconUrl;
    private String criteriaDescription;
    private int minCreditsEarned;
    private int minSessionsCompleted;
    private double minAvgRating;
    private int minEndorsements;

    public int getBadgeId() { return badgeId; }
    public void setBadgeId(int badgeId) { this.badgeId = badgeId; }

    public String getBadgeName() { return badgeName; }
    public void setBadgeName(String badgeName) { this.badgeName = badgeName; }

    public String getBadgeDescription() { return badgeDescription; }
    public void setBadgeDescription(String badgeDescription) { this.badgeDescription = badgeDescription; }

    public String getBadgeIconUrl() { return badgeIconUrl; }
    public void setBadgeIconUrl(String badgeIconUrl) { this.badgeIconUrl = badgeIconUrl; }

    public String getCriteriaDescription() { return criteriaDescription; }
    public void setCriteriaDescription(String criteriaDescription) { this.criteriaDescription = criteriaDescription; }

    public int getMinCreditsEarned() { return minCreditsEarned; }
    public void setMinCreditsEarned(int minCreditsEarned) { this.minCreditsEarned = minCreditsEarned; }

    public int getMinSessionsCompleted() { return minSessionsCompleted; }
    public void setMinSessionsCompleted(int minSessionsCompleted) { this.minSessionsCompleted = minSessionsCompleted; }

    public double getMinAvgRating() { return minAvgRating; }
    public void setMinAvgRating(double minAvgRating) { this.minAvgRating = minAvgRating; }

    public int getMinEndorsements() { return minEndorsements; }
    public void setMinEndorsements(int minEndorsements) { this.minEndorsements = minEndorsements; }

    @Override
    public String toString() {
        return "\uD83C\uDFC5 " + badgeName + " - " + badgeDescription;
    }
}
