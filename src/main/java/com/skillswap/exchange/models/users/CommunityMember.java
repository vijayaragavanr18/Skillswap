package com.skillswap.exchange.models.users;

import com.skillswap.exchange.interfaces.*;
import com.skillswap.exchange.models.credits.TimeWallet;
import com.skillswap.exchange.models.scheduling.Booking;
import com.skillswap.exchange.models.scheduling.TimeSlot;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * A full community member who can both provide and seek skills.
 * Implements multiple interfaces demonstrating multiple implementation.
 */
public class CommunityMember extends User
        implements Exchangeable, Bookable, Verifiable, Ratable, Creditable, Notifiable {

    private List<String> reviews = new ArrayList<>();
    private double totalRating = 0;
    private int ratingCount = 0;
    private int unreadNotifications = 0;

    public CommunityMember() {
        this.userType = "COMMUNITY_MEMBER";
        this.isActive = true;
        this.trustScore = 50;
    }

    @Override
    public String getRole() { return "Community Member"; }

    @Override
    public boolean canCreateOffering() { return true; }

    @Override
    public int getMaxCreditLimit() { return 1000; }

    @Override
    protected void assignInitialCredits() {
        if (this.wallet == null) {
            this.wallet = new TimeWallet();
            this.wallet.setOwner(this);
        }
        this.wallet.setCreditBalance(10); // Welcome bonus
    }

    // ===== Exchangeable =====
    @Override
    public void proposeExchange(User otherParty) {
        System.out.println(username + " proposed an exchange with " + otherParty.getUsername());
    }

    @Override
    public boolean acceptExchange() {
        System.out.println(username + " accepted the exchange");
        return true;
    }

    @Override
    public void rejectExchange(String reason) {
        System.out.println(username + " rejected exchange: " + reason);
    }

    @Override
    public void completeExchange() {
        System.out.println(username + " completed the exchange");
    }

    // ===== Bookable =====
    @Override
    public boolean isAvailable(Date date, TimeSlot slot) {
        return true; // Simplified; real check would query availability_slots
    }

    @Override
    public Booking createBooking(User user, Date date, TimeSlot slot) {
        Booking booking = new Booking();
        booking.setRequesterId(user.getUserId());
        booking.setBookingDate(new java.sql.Date(date.getTime()));
        booking.setStartTime(slot.getStartTime());
        booking.setEndTime(slot.getEndTime());
        booking.setStatus("PENDING");
        return booking;
    }

    @Override
    public void confirmBooking(int bookingId) {
        System.out.println("Booking " + bookingId + " confirmed by " + username);
    }

    @Override
    public void cancelBooking(int bookingId, String reason) {
        System.out.println("Booking " + bookingId + " cancelled: " + reason);
    }

    // ===== Verifiable =====
    @Override
    public void requestVerification() {
        System.out.println(username + " requested verification");
    }

    @Override
    public boolean passVerificationTest() {
        return endorsementCount >= 3;
    }

    @Override
    public void addEndorsement(User endorser, String comment) {
        endorsementCount++;
        System.out.println(endorser.getUsername() + " endorsed " + username + ": " + comment);
    }

    @Override
    public int getTrustScore() { return trustScore; }

    // ===== Ratable =====
    @Override
    public void addRating(User rater, int stars, String review) {
        if (stars < 1 || stars > 5) throw new IllegalArgumentException("Rating must be 1-5");
        totalRating += stars;
        ratingCount++;
        averageRating = totalRating / ratingCount;
        reviews.add(rater.getUsername() + " (" + stars + "★): " + review);
    }

    @Override
    public double getAverageRating() { return averageRating; }

    @Override
    public List<String> getReviews() { return new ArrayList<>(reviews); }

    // ===== Creditable =====
    @Override
    public void earnCredits(int amount, String source) {
        if (wallet != null) wallet.creditAmount(amount, source);
    }

    @Override
    public void spendCredits(int amount, String purpose) {
        if (wallet != null) wallet.debitAmount(amount, purpose);
    }

    @Override
    public int getBalance() {
        return wallet != null ? wallet.getCreditBalance() : 0;
    }

    @Override
    public boolean hasMinimumBalance(int required) {
        return getBalance() >= required;
    }

    // ===== Notifiable =====
    @Override
    public void sendNotification(String title, String message) {
        unreadNotifications++;
        System.out.println("[Notification for " + username + "] " + title + ": " + message);
    }

    @Override
    public void markNotificationRead(int notificationId) {
        if (unreadNotifications > 0) unreadNotifications--;
    }

    @Override
    public int getUnreadNotificationCount() { return unreadNotifications; }
}
