package com.skillswap.exchange.service;

import com.skillswap.exchange.dao.impl.BookingDAOImpl;
import com.skillswap.exchange.enums.BookingStatus;
import com.skillswap.exchange.exceptions.BookingConflictException;
import com.skillswap.exchange.models.scheduling.Booking;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import com.skillswap.exchange.util.NotificationUtil;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Service for managing bookings.
 * Uses synchronized method to prevent double-booking.
 */
public class BookingService {
    private BookingDAOImpl bookingDAO;

    public BookingService() {
        this.bookingDAO = new BookingDAOImpl();
    }

    /**
     * Synchronized method to create a booking and prevent double-booking.
     * Only one thread can execute this at a time.
     */
    public synchronized Booking createBooking(int seekerId, int providerId, int offeringId,
                                               Integer requestId, LocalDate bookingDate,
                                               LocalTime startTime, LocalTime endTime,
                                               String location) throws SQLException, BookingConflictException {
        LoggerUtil.info("🔒 Acquiring lock for booking creation...");

        java.sql.Date sqlDate = java.sql.Date.valueOf(bookingDate);
        java.sql.Time sqlStart = java.sql.Time.valueOf(startTime);
        java.sql.Time sqlEnd = java.sql.Time.valueOf(endTime);

        // Check for conflicts - is the provider's slot already booked?
        if (!bookingDAO.isSlotAvailable(offeringId, sqlDate, sqlStart, sqlEnd)) {
            throw new BookingConflictException(
                "This offering already has a booking on " + bookingDate +
                " between " + startTime + " and " + endTime
            );
        }

        // Check if seeker has a conflicting booking too
        if (!bookingDAO.isUserSlotAvailable(seekerId, sqlDate, sqlStart, sqlEnd)) {
            throw new BookingConflictException(
                "Seeker " + seekerId + " already has a booking on " + bookingDate +
                " between " + startTime + " and " + endTime
            );
        }

        Booking booking = new Booking();
        booking.setSeekerId(seekerId);
        booking.setProviderId(providerId);
        booking.setOfferingId(offeringId);
        booking.setRequestId(requestId);
        booking.setBookingDate(bookingDate);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus(BookingStatus.PENDING);
        booking.setLocation(location);

        bookingDAO.createBooking(booking);
        LoggerUtil.info("✅ Booking created: " + booking.getBookingId() + " (Provider: " + providerId + ", Seeker: " + seekerId + ")");

        // Send notifications
        try {
            NotificationUtil.sendBookingConfirmation(seekerId, booking.getBookingId());
        } catch (Exception e) {
            LoggerUtil.error("Failed to send booking notification", e);
        }

        return booking;
    }

    public Booking getBookingById(int bookingId) throws SQLException {
        return bookingDAO.getBookingById(bookingId);
    }

    public List<Booking> getBookingsByUser(int userId) throws SQLException {
        return bookingDAO.getBookingsByUser(userId);
    }

    public List<Booking> getUpcomingBookings(int userId) throws SQLException {
        return bookingDAO.getUpcomingBookings(userId);
    }

    /**
     * Confirm a booking (provider action).
     */
    public synchronized void confirmBooking(int bookingId, int providerId) throws SQLException {
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found: " + bookingId);
        }
        if (booking.getProviderId() != providerId) {
            throw new IllegalStateException("Only the provider can confirm a booking");
        }
        if (!"PENDING".equals(booking.getStatus())) {
            throw new IllegalStateException("Booking is not in PENDING status");
        }
        booking.setStatus("CONFIRMED");
        bookingDAO.updateBooking(booking);
        LoggerUtil.info("Booking " + bookingId + " confirmed by provider " + providerId);
    }

    /**
     * Cancel a booking.
     */
    public synchronized void cancelBooking(int bookingId, int userId) throws SQLException {
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found: " + bookingId);
        }
        if (booking.getSeekerId() != userId && booking.getProviderId() != userId) {
            throw new IllegalStateException("Only the seeker or provider can cancel a booking");
        }
        if ("COMPLETED".equals(booking.getStatus()) || "CANCELLED".equals(booking.getStatus())) {
            throw new IllegalStateException("Booking is already " + booking.getStatus());
        }
        booking.setStatus("CANCELLED");
        bookingDAO.updateBooking(booking);
        LoggerUtil.info("Booking " + bookingId + " cancelled by user " + userId);
    }
}
