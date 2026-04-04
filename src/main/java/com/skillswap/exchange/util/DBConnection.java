package com.skillswap.exchange.util;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Singleton pattern for database connection management.
 * Ensures only one connection instance exists throughout the application.
 */
public class DBConnection {
    private static DBConnection instance;
    private Connection connection;

    private DBConnection() {
        try {
            Class.forName("org.postgresql.Driver");
            String url = ConfigReader.get("db.url", "jdbc:postgresql://localhost:5432/skillswap_db");
            String username = ConfigReader.get("db.username", "postgres");
            String password = ConfigReader.get("db.password", "your_password");

            connection = DriverManager.getConnection(url, username, password);
            LoggerUtil.info("Database connection established successfully.");
        } catch (Exception e) {
            LoggerUtil.error("Database connection failed", e);
            throw new RuntimeException("Database connection failed: " + e.getMessage(), e);
        }
    }

    /**
     * Returns the singleton instance. Thread-safe with synchronized.
     */
    public static synchronized DBConnection getInstance() {
        if (instance == null || isConnectionClosed()) {
            instance = new DBConnection();
        }
        return instance;
    }

    /**
     * Returns the underlying JDBC connection.
     */
    public Connection getConnection() {
        return connection;
    }

    private static boolean isConnectionClosed() {
        try {
            return instance != null && (instance.connection == null || instance.connection.isClosed());
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Closes the database connection.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                LoggerUtil.info("Database connection closed.");
            }
        } catch (Exception e) {
            LoggerUtil.error("Error closing database connection", e);
        }
    }
}
