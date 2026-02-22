package com.skillswap.exchange.interfaces;

import com.skillswap.exchange.models.scheduling.Booking;
import com.skillswap.exchange.models.scheduling.TimeSlot;
import com.skillswap.exchange.models.users.User;
import java.util.Date;

/**
 * Defines the contract for entities that can be booked (offerings, workshops, etc.).
 */
public interface Bookable {
    boolean isAvailable(Date date, TimeSlot slot);
    Booking createBooking(User user, Date date, TimeSlot slot);
    void confirmBooking(int bookingId);
    void cancelBooking(int bookingId, String reason);
}
