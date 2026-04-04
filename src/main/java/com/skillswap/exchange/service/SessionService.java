package com.skillswap.exchange.service;

import com.skillswap.exchange.dao.impl.SessionDAOImpl;
import com.skillswap.exchange.dao.impl.TransactionDAOImpl;
import com.skillswap.exchange.dao.impl.BookingDAOImpl;
import com.skillswap.exchange.enums.BookingStatus;
import com.skillswap.exchange.enums.SessionStatus;
import com.skillswap.exchange.enums.TransactionType;
import com.skillswap.exchange.exceptions.SessionCompletionException;
import com.skillswap.exchange.exceptions.SessionNotCompletedException;
import com.skillswap.exchange.models.credits.CreditEarning;
import com.skillswap.exchange.models.credits.CreditSpending;
import com.skillswap.exchange.models.scheduling.Booking;
import com.skillswap.exchange.models.sessions.Session;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import com.skillswap.exchange.util.TimeCalculator;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing sessions with transaction management.
 * Demonstrates try-with-resources and JDBC transaction (setAutoCommit, commit, rollback).
 */
public class SessionService {
    private SessionDAOImpl sessionDAO;
    private TransactionDAOImpl transactionDAO;
    private BookingDAOImpl bookingDAO;

    public SessionService() {
        this.sessionDAO = new SessionDAOImpl();
        this.transactionDAO = new TransactionDAOImpl();
        this.bookingDAO = new BookingDAOImpl();
    }

    /**
     * Start a session from a confirmed booking.
     */
    public Session startSession(int bookingId) throws SQLException {
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found: " + bookingId);
        }
        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new IllegalStateException("Booking must be CONFIRMED to start a session");
        }

        Session session = new Session();
        session.setBookingId(bookingId);
        session.setProviderId(booking.getProviderId());
        session.setSeekerId(booking.getSeekerId());
        session.setStartTime(Timestamp.valueOf(LocalDateTime.now()));
        session.setStatus(SessionStatus.IN_PROGRESS);

        sessionDAO.createSession(session);
        LoggerUtil.info("Session started: " + session.getSessionId() + " for booking " + bookingId);
        return session;
    }

    /**
     * Complete a session and handle credit transfer using JDBC transaction management.
     * Uses setAutoCommit(false), commit(), and rollback() for atomicity.
     * Uses try-with-resources for JDBC resource management.
     */
    public void completeSession(int sessionId, int durationMinutes, double rating,
                                String feedbackNotes) throws SessionCompletionException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false); // BEGIN TRANSACTION

            LoggerUtil.info("🔄 Starting session completion transaction for session " + sessionId);

            // 1. Get session details
            Session session = sessionDAO.getSessionById(sessionId);
            if (session == null) {
                throw new SessionCompletionException("Session not found: " + sessionId);
            }
            if (session.getStatus() != SessionStatus.IN_PROGRESS) {
                throw new SessionCompletionException("Session is not IN_PROGRESS: " + session.getStatus());
            }

            // 2. Calculate credits earned
            double creditsEarned = TimeCalculator.calculateSessionCredits(durationMinutes);

            // 3. Update session
            session.setEndTime(Timestamp.valueOf(LocalDateTime.now()));
            session.setDurationMinutes(durationMinutes);
            session.setCreditsExchanged(creditsEarned);
            session.setStatus(SessionStatus.COMPLETED);
            sessionDAO.updateSession(session);

            // 4. Debit seeker's wallet
            String debitSql = "UPDATE time_wallets SET credit_balance = credit_balance - ?, " +
                              "lifetime_spent = lifetime_spent + ? WHERE user_id = ? AND credit_balance >= ?";
            try (PreparedStatement pstmt = conn.prepareStatement(debitSql)) {
                pstmt.setDouble(1, creditsEarned);
                pstmt.setDouble(2, creditsEarned);
                pstmt.setInt(3, session.getSeekerId());
                pstmt.setDouble(4, creditsEarned);
                int rows = pstmt.executeUpdate();
                if (rows == 0) {
                    throw new SessionCompletionException("Seeker has insufficient credits");
                }
            }

            // 5. Credit provider's wallet
            String creditSql = "UPDATE time_wallets SET credit_balance = credit_balance + ?, " +
                               "lifetime_earned = lifetime_earned + ? WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(creditSql)) {
                pstmt.setDouble(1, creditsEarned);
                pstmt.setDouble(2, creditsEarned);
                pstmt.setInt(3, session.getProviderId());
                pstmt.executeUpdate();
            }

            // 6. Record spending transaction for seeker
            String txnSql = "INSERT INTO transactions (wallet_id, transaction_type, amount, description, related_session_id) " +
                            "VALUES ((SELECT wallet_id FROM time_wallets WHERE user_id = ?), ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(txnSql)) {
                pstmt.setInt(1, session.getSeekerId());
                pstmt.setString(2, TransactionType.SPENDING.name());
                pstmt.setDouble(3, creditsEarned);
                pstmt.setString(4, "Session #" + sessionId + " - Credits spent");
                pstmt.setInt(5, sessionId);
                pstmt.executeUpdate();
            }

            // 7. Record earning transaction for provider
            try (PreparedStatement pstmt = conn.prepareStatement(txnSql)) {
                pstmt.setInt(1, session.getProviderId());
                pstmt.setString(2, TransactionType.EARNING.name());
                pstmt.setDouble(3, creditsEarned);
                pstmt.setString(4, "Session #" + sessionId + " - Credits earned");
                pstmt.setInt(5, sessionId);
                pstmt.executeUpdate();
            }

            // 8. Update booking status
            String bookingSql = "UPDATE bookings SET status = 'COMPLETED' WHERE booking_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(bookingSql)) {
                pstmt.setInt(1, session.getBookingId());
                pstmt.executeUpdate();
            }

            // 9. Update analytics
            String analyticsSql = "UPDATE user_analytics SET sessions_conducted = sessions_conducted + 1 WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(analyticsSql)) {
                pstmt.setInt(1, session.getProviderId());
                pstmt.executeUpdate();
            }
            String seekerAnalyticsSql = "UPDATE user_analytics SET sessions_attended = sessions_attended + 1 WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(seekerAnalyticsSql)) {
                pstmt.setInt(1, session.getSeekerId());
                pstmt.executeUpdate();
            }

            // 10. Save review if rating provided
            if (rating > 0) {
                String reviewSql = "INSERT INTO reviews (session_id, reviewer_id, reviewee_id, rating, review_text) " +
                                   "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(reviewSql)) {
                    pstmt.setInt(1, sessionId);
                    pstmt.setInt(2, session.getSeekerId());
                    pstmt.setInt(3, session.getProviderId());
                    pstmt.setDouble(4, rating);
                    pstmt.setString(5, feedbackNotes);
                    pstmt.executeUpdate();
                }
            }

            conn.commit(); // COMMIT TRANSACTION
            LoggerUtil.info("✅ Session " + sessionId + " completed. Credits transferred: " + creditsEarned);

        } catch (Exception e) {
            // ROLLBACK on any failure
            if (conn != null) {
                try {
                    conn.rollback();
                    LoggerUtil.error("❌ Transaction rolled back for session " + sessionId, e);
                } catch (SQLException rollbackEx) {
                    LoggerUtil.error("Failed to rollback transaction", rollbackEx);
                }
            }
            throw new SessionCompletionException("Failed to complete session: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Reset auto-commit
                } catch (SQLException e) {
                    LoggerUtil.error("Failed to reset auto-commit", e);
                }
            }
        }
    }

    /**
     * Cancel a session.
     */
    public void cancelSession(int sessionId, String reason) throws SQLException {
        Session session = sessionDAO.getSessionById(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }
        if (!session.getStatus().canTransitionTo(SessionStatus.CANCELLED)) {
            throw new IllegalStateException("Cannot cancel session in status: " + session.getStatus());
        }
        session.setStatus(SessionStatus.CANCELLED);
        sessionDAO.updateSession(session);

        // Update analytics (placeholder as sessions_cancelled doesn't exist in schema)
        String sql = "UPDATE user_analytics SET last_updated = NOW() WHERE user_id IN (?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, session.getProviderId());
            pstmt.setInt(2, session.getSeekerId());
            pstmt.executeUpdate();
        }

        LoggerUtil.info("Session " + sessionId + " cancelled. Reason: " + reason);
    }

    public Session getSessionById(int sessionId) throws SQLException {
        return sessionDAO.getSessionById(sessionId);
    }

    public List<Session> getSessionsByUser(int userId) throws SQLException {
        return sessionDAO.getSessionsByUser(userId);
    }

    public List<Session> getSessionsInNext24Hours() throws SQLException {
        return sessionDAO.getSessionsInNext24Hours();
    }
}
