package com.skillswap.exchange.models.requests;

import com.skillswap.exchange.enums.RequestStatus;
import com.skillswap.exchange.enums.ServiceMode;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * Represents a service request posted by a user seeking a skill.
 */
public class ServiceRequest {
    private int requestId;
    private int requesterId;
    private String skillCategory;
    private String title;
    private String description;
    private String preferredSkillLevel;
    private Date preferredDate;
    private Time preferredTimeSlot;
    private ServiceMode serviceMode;
    private double maxDistanceKm;
    private int urgencyScore;
    private int budgetCredits;
    private RequestStatus status;
    private Timestamp createdDate;
    private Timestamp expiryDate;
    private Integer matchedOfferingId;
    private int seekerId;
    private int skillId;
    private int durationMinutes;
    private String preferredSchedule;

    public ServiceRequest() {
        this.status = RequestStatus.OPEN;
        this.urgencyScore = 5;
    }

    public int getUrgencyScore() { return urgencyScore; }

    // Getters and Setters
    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }

    public int getRequesterId() { return requesterId; }
    public void setRequesterId(int requesterId) { this.requesterId = requesterId; }

    public String getSkillCategory() { return skillCategory; }
    public void setSkillCategory(String skillCategory) { this.skillCategory = skillCategory; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPreferredSkillLevel() { return preferredSkillLevel; }
    public void setPreferredSkillLevel(String preferredSkillLevel) { this.preferredSkillLevel = preferredSkillLevel; }

    public Date getPreferredDate() { return preferredDate; }
    public void setPreferredDate(Date preferredDate) { this.preferredDate = preferredDate; }

    public Time getPreferredTimeSlot() { return preferredTimeSlot; }
    public void setPreferredTimeSlot(Time preferredTimeSlot) { this.preferredTimeSlot = preferredTimeSlot; }

    public ServiceMode getServiceMode() { return serviceMode; }
    public void setServiceMode(ServiceMode serviceMode) { this.serviceMode = serviceMode; }

    public double getMaxDistanceKm() { return maxDistanceKm; }
    public void setMaxDistanceKm(double maxDistanceKm) { this.maxDistanceKm = maxDistanceKm; }

    public void setUrgencyScore(int urgencyScore) {
        this.urgencyScore = Math.max(1, Math.min(10, urgencyScore));
    }

    public int getBudgetCredits() { return budgetCredits; }
    public void setBudgetCredits(int budgetCredits) { this.budgetCredits = budgetCredits; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public Timestamp getCreatedDate() { return createdDate; }
    public void setCreatedDate(Timestamp createdDate) { this.createdDate = createdDate; }

    public Timestamp getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Timestamp expiryDate) { this.expiryDate = expiryDate; }

    public Integer getMatchedOfferingId() { return matchedOfferingId; }
    public void setMatchedOfferingId(Integer matchedOfferingId) { this.matchedOfferingId = matchedOfferingId; }

    public int getSeekerId() { return seekerId != 0 ? seekerId : requesterId; }
    public void setSeekerId(int seekerId) { this.seekerId = seekerId; this.requesterId = seekerId; }

    public int getSkillId() { return skillId; }
    public void setSkillId(int skillId) { this.skillId = skillId; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getPreferredSchedule() { return preferredSchedule; }
    public void setPreferredSchedule(String preferredSchedule) { this.preferredSchedule = preferredSchedule; }

    @Override
    public String toString() {
        return "[" + requestId + "] " + title + " (" + skillCategory + ") " + status;
    }
}
