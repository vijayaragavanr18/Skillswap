package com.skillswap.exchange.dao.impl;

import com.skillswap.exchange.dao.interfaces.BookingDAO;
import com.skillswap.exchange.models.scheduling.Booking;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of BookingDAO with full CRUD operations.
 */
public class BookingDAOImpl implements BookingDAO {
    private Connection connection;

    public BookingDAOImpl() {
        this.connection = DBConnection.getInstance().getConnection();
    }

    @Override
    public void createBooking(Booking booking) throws SQLException {
        String sql = "INSERT INTO bookings (offering_id, requester_id, request_id, booking_date, " +
                     "start_time, end_time, duration_minutes, location, meeting_link, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING booking_id";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, booking.getOfferingId());
            pstmt.setInt(2, booking.getRequesterId());
            if (booking.getRequestId() != null) {
                pstmt.setInt(3, booking.getRequestId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            pstmt.setDate(4, booking.getBookingDate());
            pstmt.setTime(5, booking.getStartTime());
            pstmt.setTime(6, booking.getEndTime());
            pstmt.setInt(7, booking.getDurationMinutes());
            pstmt.setString(8, booking.getLocation());
            pstmt.setString(9, booking.getMeetingLink());
            pstmt.setString(10, booking.getStatus() != null ? booking.getStatus() : "PENDING");

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                booking.setBookingId(rs.getInt("booking_id"));
            }
            LoggerUtil.info("Booking created: ID " + booking.getBookingId()
                    + " (Offering: " + booking.getOfferingId() + ", Requester: " + booking.getRequesterId() + ")");
        }
    }

    @Override
    public Booking getBookingById(int bookingId) throws SQLException {
        String sql = "SELECT b.*, so.provider_id FROM bookings b LEFT JOIN skill_offerings so ON b.offering_id = so.offering_id WHERE b.booking_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetWithProvider(rs);
            }
            return null;
        }
    }

    @Override
    public List<Booking> getBookingsByUser(int userId) throws SQLException {
        String sql = "SELECT b.*, so.provider_id FROM bookings b LEFT JOIN skill_offerings so ON b.offering_id = so.offering_id WHERE b.requester_id = ? ORDER BY b.booking_date DESC, b.start_time DESC";
        List<Booking> bookings = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(mapResultSetWithProvider(rs));
            }
        }
        return bookings;
    }

    @Override
    public List<Booking> getBookingsByOffering(int offeringId) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE offering_id = ? ORDER BY booking_date DESC, start_time DESC";
        List<Booking> bookings = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, offeringId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(mapResultSet(rs));
            }
        }
        return bookings;
    }

    @Override
    public void updateBookingStatus(int bookingId, String status) throws SQLException {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, bookingId);
            pstmt.executeUpdate();
            LoggerUtil.info("Booking " + bookingId + " status updated to " + status);
        }
    }

    @Override
    public boolean isSlotAvailable(int offeringId, Date bookingDate, Time startTime, Time endTime) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE offering_id = ? AND booking_date = ? " +
                     "AND start_time = ? AND status != 'CANCELLED'";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, offeringId);
            pstmt.setDate(2, bookingDate);
            pstmt.setTime(3, startTime);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
            return true;
        }
    }

    @Override
    public void deleteBooking(int bookingId) throws SQLException {
        String sql = "DELETE FROM bookings WHERE booking_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            pstmt.executeUpdate();
            LoggerUtil.info("Booking deleted: ID " + bookingId);
        }
    }

    public void updateBooking(Booking booking) throws SQLException {
        updateBookingStatus(booking.getBookingId(), booking.getStatus());
    }

    public List<Booking> getUpcomingBookings(int userId) throws SQLException {
        String sql = "SELECT b.*, so.provider_id FROM bookings b LEFT JOIN skill_offerings so ON b.offering_id = so.offering_id WHERE b.requester_id = ? AND b.booking_date >= CURRENT_DATE AND b.status != 'CANCELLED' ORDER BY b.booking_date, b.start_time";
        List<Booking> bookings = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(mapResultSetWithProvider(rs));
            }
        }
        return bookings;
    }

    public boolean isUserSlotAvailable(int userId, java.sql.Date bookingDate, java.sql.Time startTime, java.sql.Time endTime) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE requester_id = ? AND booking_date = ? AND start_time = ? AND status != 'CANCELLED'";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setDate(2, bookingDate);
            pstmt.setTime(3, startTime);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
            return true;
        }
    }

    private Booking mapResultSetWithProvider(ResultSet rs) throws SQLException {
        Booking booking = mapResultSet(rs);
        try { booking.setProviderId(rs.getInt("provider_id")); } catch (SQLException e) {}
        booking.setSeekerId(booking.getRequesterId());
        return booking;
    }

    /**
     * Maps a ResultSet row to a Booking object.
     */
    private Booking mapResultSet(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setOfferingId(rs.getInt("offering_id"));
        booking.setRequesterId(rs.getInt("requester_id"));
        int requestId = rs.getInt("request_id");
        if (!rs.wasNull()) {
            booking.setRequestId(requestId);
        }
        booking.setBookingDate(rs.getDate("booking_date"));
        booking.setStartTime(rs.getTime("start_time"));
        booking.setEndTime(rs.getTime("end_time"));
        booking.setDurationMinutes(rs.getInt("duration_minutes"));
        booking.setLocation(rs.getString("location"));
        booking.setMeetingLink(rs.getString("meeting_link"));
        booking.setStatus(rs.getString("status"));
        booking.setCreatedTimestamp(rs.getTimestamp("created_timestamp"));
        booking.setConfirmedTimestamp(rs.getTimestamp("confirmed_timestamp"));
        return booking;
    }
}
