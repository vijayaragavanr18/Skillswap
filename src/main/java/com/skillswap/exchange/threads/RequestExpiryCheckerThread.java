package com.skillswap.exchange.threads;

import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;

import java.sql.*;

/**
 * Runnable that checks for expired service requests.
 * Implements Runnable interface (as required by spec).
 * Runs every 1 hour. Expires requests older than 7 days.
 */
public class RequestExpiryCheckerThread implements Runnable {
    private volatile boolean running = true;
    private static final long CHECK_INTERVAL_MS = 60 * 60 * 1000; // 1 hour
    private static final int EXPIRY_DAYS = 7;

    @Override
    public void run() {
        LoggerUtil.info("⏳ RequestExpiryCheckerThread started (checking every 1 hour)");
        while (running) {
            try {
                checkAndExpireRequests();
                Thread.sleep(CHECK_INTERVAL_MS);
            } catch (InterruptedException e) {
                LoggerUtil.info("RequestExpiryCheckerThread interrupted, shutting down...");
                running = false;
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                LoggerUtil.error("Error in RequestExpiryCheckerThread", e);
                try { Thread.sleep(60000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
    }

    private void checkAndExpireRequests() {
        String sql = "UPDATE service_requests SET status = 'EXPIRED' " +
                     "WHERE status = 'OPEN' AND created_at < NOW() - INTERVAL '" + EXPIRY_DAYS + " days'";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                int expired = pstmt.executeUpdate();
                if (expired > 0) {
                    LoggerUtil.info("⏳ Expired " + expired + " service requests (older than " + EXPIRY_DAYS + " days)");
                }
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to check expired requests", e);
        }
    }

    public void stop() {
        running = false;
    }
}
