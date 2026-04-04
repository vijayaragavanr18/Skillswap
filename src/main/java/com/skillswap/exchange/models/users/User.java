package com.skillswap.exchange.models.users;

import com.skillswap.exchange.models.credits.TimeWallet;
import java.sql.Timestamp;

/**
 * Abstract base class for all user types in SkillSwap.
 * Demonstrates abstraction, encapsulation, and the template method pattern.
 */
public abstract class User {
    protected int userId;
    protected String username;
    protected String email;
    protected String passwordHash;
    protected String fullName;
    protected String phone;
    protected String address;
    protected String city;
    protected String pincode;
    protected double latitude;
    protected double longitude;
    protected String userType;
    protected String bio;
    protected String profilePhotoUrl;
    protected boolean isActive;
    protected boolean isVerified;
    protected Timestamp registrationDate;
    protected Timestamp lastLogin;
    protected TimeWallet wallet;
    protected int trustScore;
    protected double averageRating;
    protected double completionRate;
    protected int endorsementCount;
    protected int disputeCount;
    protected int monthsActive;

    // Abstract methods to be implemented by subclasses
    public abstract String getRole();
    public abstract boolean canCreateOffering();
    public abstract int getMaxCreditLimit();
    protected abstract void assignInitialCredits();

    /**
     * Template method: orchestrates the full registration flow.
     */
    public final void completeRegistration() {
        validateDetails();
        assignInitialCredits();
    }

    private void validateDetails() {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }
    }

    // Getters and Setters with encapsulation
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        this.username = username.trim();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }
        this.email = email.trim().toLowerCase();
    }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getProfilePhotoUrl() { return profilePhotoUrl; }
    public void setProfilePhotoUrl(String profilePhotoUrl) { this.profilePhotoUrl = profilePhotoUrl; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }

    public Timestamp getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(Timestamp registrationDate) { this.registrationDate = registrationDate; }

    public Timestamp getLastLogin() { return lastLogin; }
    public void setLastLogin(Timestamp lastLogin) { this.lastLogin = lastLogin; }

    public TimeWallet getWallet() { return wallet; }
    public void setWallet(TimeWallet wallet) { this.wallet = wallet; }

    public int getTrustScore() { return trustScore; }
    public void setTrustScore(int trustScore) { this.trustScore = Math.max(0, Math.min(100, trustScore)); }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public double getCompletionRate() { return completionRate; }
    public void setCompletionRate(double completionRate) { this.completionRate = completionRate; }

    public int getEndorsementCount() { return endorsementCount; }
    public void setEndorsementCount(int endorsementCount) { this.endorsementCount = endorsementCount; }

    public int getDisputeCount() { return disputeCount; }
    public void setDisputeCount(int disputeCount) { this.disputeCount = disputeCount; }

    public int getMonthsActive() { return monthsActive; }
    public void setMonthsActive(int monthsActive) { this.monthsActive = monthsActive; }

    @Override
    public String toString() {
        return getRole() + " [" + userId + "] " + username + " (" + fullName + ")";
    }
}
