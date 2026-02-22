package com.skillswap.exchange.models.scheduling;

import java.sql.Time;

/**
 * Represents a time slot for scheduling.
 * Implements Comparable for use in TreeSet.
 */
public class TimeSlot implements Comparable<TimeSlot> {
    private int slotId;
    private int offeringId;
    private int dayOfWeek;
    private java.sql.Date specificDate;
    private Time startTime;
    private Time endTime;
    private boolean isBooked;
    private boolean isRecurring;

    public int getSlotId() { return slotId; }
    public void setSlotId(int slotId) { this.slotId = slotId; }

    public int getOfferingId() { return offeringId; }
    public void setOfferingId(int offeringId) { this.offeringId = offeringId; }

    public int getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(int dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public java.sql.Date getSpecificDate() { return specificDate; }
    public void setSpecificDate(java.sql.Date specificDate) { this.specificDate = specificDate; }

    public Time getStartTime() { return startTime; }
    public void setStartTime(Time startTime) { this.startTime = startTime; }

    public Time getEndTime() { return endTime; }
    public void setEndTime(Time endTime) { this.endTime = endTime; }

    public boolean isBooked() { return isBooked; }
    public void setBooked(boolean booked) { isBooked = booked; }

    public boolean isRecurring() { return isRecurring; }
    public void setRecurring(boolean recurring) { isRecurring = recurring; }

    @Override
    public int compareTo(TimeSlot other) {
        int dateCompare = 0;
        if (this.specificDate != null && other.specificDate != null) {
            dateCompare = this.specificDate.compareTo(other.specificDate);
        }
        if (dateCompare != 0) return dateCompare;
        return this.startTime.compareTo(other.startTime);
    }

    @Override
    public String toString() {
        return (specificDate != null ? specificDate + " " : "Day " + dayOfWeek + " ") +
               startTime + " - " + endTime + (isBooked ? " [BOOKED]" : " [AVAILABLE]");
    }
}
