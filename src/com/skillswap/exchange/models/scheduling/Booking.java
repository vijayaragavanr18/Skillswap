package com.skillswap.exchange.models.scheduling;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * Represents a booking for a skill offering session.
 */
public class Booking {
    private int bookingId;
    private int offeringId;
    private int requesterId;
    private Integer requestId;
    private Date bookingDate;
    private Time startTime;
    private Time endTime;
    private int durationMinutes;
    private String location;
    private String meetingLink;
    private String status;
    private Timestamp createdTimestamp;
    private Timestamp confirmedTimestamp;
    private int providerId;
    private int seekerId;

    public Booking() {
        this.status = "PENDING";
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getOfferingId() { return offeringId; }
    public void setOfferingId(int offeringId) { this.offeringId = offeringId; }

    public int getRequesterId() { return requesterId; }
    public void setRequesterId(int requesterId) { this.requesterId = requesterId; }

    public Integer getRequestId() { return requestId; }
    public void setRequestId(Integer requestId) { this.requestId = requestId; }

    public Date getBookingDate() { return bookingDate; }
    public void setBookingDate(Date bookingDate) { this.bookingDate = bookingDate; }

    public Time getStartTime() { return startTime; }
    public void setStartTime(Time startTime) { this.startTime = startTime; }

    public Time getEndTime() { return endTime; }
    public void setEndTime(Time endTime) { this.endTime = endTime; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getMeetingLink() { return meetingLink; }
    public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedTimestamp() { return createdTimestamp; }
    public void setCreatedTimestamp(Timestamp createdTimestamp) { this.createdTimestamp = createdTimestamp; }

    public Timestamp getConfirmedTimestamp() { return confirmedTimestamp; }
    public void setConfirmedTimestamp(Timestamp confirmedTimestamp) { this.confirmedTimestamp = confirmedTimestamp; }

    public int getProviderId() { return providerId; }
    public void setProviderId(int providerId) { this.providerId = providerId; }

    public int getSeekerId() { return seekerId; }
    public void setSeekerId(int seekerId) { this.seekerId = seekerId; }

    // Overloaded setters for LocalDate/LocalTime compatibility
    public void setBookingDate(java.time.LocalDate date) { this.bookingDate = java.sql.Date.valueOf(date); }
    public void setStartTime(java.time.LocalTime time) { this.startTime = java.sql.Time.valueOf(time); }
    public void setEndTime(java.time.LocalTime time) { this.endTime = java.sql.Time.valueOf(time); }

    // Overloaded setter for BookingStatus enum
    public void setStatus(com.skillswap.exchange.enums.BookingStatus status) { this.status = status.name(); }

    @Override
    public String toString() {
        return "Booking [" + bookingId + "] " + bookingDate + " " + startTime + "-" + endTime + " (" + status + ")";
    }
}
