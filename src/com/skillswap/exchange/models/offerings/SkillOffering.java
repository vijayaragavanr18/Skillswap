package com.skillswap.exchange.models.offerings;

import com.skillswap.exchange.enums.ServiceMode;
import java.sql.Timestamp;

/**
 * Represents a skill offering from a provider.
 */
public class SkillOffering {
    private int offeringId;
    private int providerId;
    private int skillId;
    private String title;
    private String description;
    private int durationMinutes;
    private ServiceMode serviceMode;
    private double serviceRadiusKm;
    private int maxParticipants;
    private String prerequisites;
    private boolean isActive;
    private Timestamp createdDate;
    private int totalBookings;
    private double averageRating;
    private double matchScore; // Transient, used by matching algorithm

    // Getters and Setters
    public int getOfferingId() { return offeringId; }
    public void setOfferingId(int offeringId) { this.offeringId = offeringId; }

    public int getProviderId() { return providerId; }
    public void setProviderId(int providerId) { this.providerId = providerId; }

    public int getSkillId() { return skillId; }
    public void setSkillId(int skillId) { this.skillId = skillId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes < 30 || durationMinutes > 480) {
            throw new IllegalArgumentException("Duration must be 30-480 minutes");
        }
        this.durationMinutes = durationMinutes;
    }

    public ServiceMode getServiceMode() { return serviceMode; }
    public void setServiceMode(ServiceMode serviceMode) { this.serviceMode = serviceMode; }

    public double getServiceRadiusKm() { return serviceRadiusKm; }
    public void setServiceRadiusKm(double serviceRadiusKm) { this.serviceRadiusKm = serviceRadiusKm; }

    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }

    public String getPrerequisites() { return prerequisites; }
    public void setPrerequisites(String prerequisites) { this.prerequisites = prerequisites; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Timestamp getCreatedDate() { return createdDate; }
    public void setCreatedDate(Timestamp createdDate) { this.createdDate = createdDate; }

    public int getTotalBookings() { return totalBookings; }
    public void setTotalBookings(int totalBookings) { this.totalBookings = totalBookings; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public double getMatchScore() { return matchScore; }
    public void setMatchScore(double matchScore) { this.matchScore = matchScore; }

    @Override
    public String toString() {
        return "[" + offeringId + "] " + title + " (" + durationMinutes + " min, " +
               serviceMode + ") ★" + String.format("%.1f", averageRating);
    }
}
