package com.skillswap.exchange.models.community;

import java.sql.Timestamp;

/**
 * Represents a user's success story on the platform.
 */
public class SuccessStory {
    private int storyId;
    private int userId;
    private String title;
    private String storyText;
    private String skillLearned;
    private int hoursInvested;
    private String outcome;
    private String photoUrl;
    private boolean isFeatured;
    private int likeCount;
    private Timestamp createdDate;

    public int getStoryId() { return storyId; }
    public void setStoryId(int storyId) { this.storyId = storyId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getStoryText() { return storyText; }
    public void setStoryText(String storyText) { this.storyText = storyText; }

    public String getSkillLearned() { return skillLearned; }
    public void setSkillLearned(String skillLearned) { this.skillLearned = skillLearned; }

    public int getHoursInvested() { return hoursInvested; }
    public void setHoursInvested(int hoursInvested) { this.hoursInvested = hoursInvested; }

    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public boolean isFeatured() { return isFeatured; }
    public void setFeatured(boolean featured) { isFeatured = featured; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public Timestamp getCreatedDate() { return createdDate; }
    public void setCreatedDate(Timestamp createdDate) { this.createdDate = createdDate; }
}
