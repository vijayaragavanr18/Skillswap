package com.skillswap.exchange.dao.interfaces;

import com.skillswap.exchange.models.scheduling.Booking;

import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;

/**
 * DAO interface for CRUD operations on bookings.
 */
public interface BookingDAO {

    void createBooking(Booking booking) throws SQLException;

    Booking getBookingById(int bookingId) throws SQLException;

    List<Booking> getBookingsByUser(int userId) throws SQLException;

    List<Booking> getBookingsByOffering(int offeringId) throws SQLException;

    void updateBookingStatus(int bookingId, String status) throws SQLException;

    boolean isSlotAvailable(int offeringId, Date bookingDate, Time startTime, Time endTime) throws SQLException;

    void deleteBooking(int bookingId) throws SQLException;
}
