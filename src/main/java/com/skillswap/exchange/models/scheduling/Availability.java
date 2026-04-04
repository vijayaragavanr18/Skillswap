package com.skillswap.exchange.models.scheduling;

import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a user's availability schedule.
 */
public class Availability {
    private int userId;
    private List<TimeSlot> availableSlots;

    public Availability() {
        this.availableSlots = new ArrayList<>();
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public List<TimeSlot> getAvailableSlots() { return availableSlots; }
    public void setAvailableSlots(List<TimeSlot> availableSlots) { this.availableSlots = availableSlots; }

    public void addSlot(TimeSlot slot) {
        availableSlots.add(slot);
    }

    public void removeSlot(TimeSlot slot) {
        availableSlots.remove(slot);
    }

    public boolean hasAvailableSlot(java.sql.Date date, Time startTime) {
        for (TimeSlot slot : availableSlots) {
            if (!slot.isBooked() && slot.getStartTime().equals(startTime)) {
                if (slot.getSpecificDate() != null && slot.getSpecificDate().equals(date)) {
                    return true;
                }
            }
        }
        return false;
    }
}
