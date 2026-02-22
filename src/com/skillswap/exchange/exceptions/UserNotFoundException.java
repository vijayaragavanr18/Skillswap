package com.skillswap.exchange.exceptions;

/**
 * Thrown when a referenced user cannot be found in the system.
 */
public class UserNotFoundException extends Exception {
    private int userId;
    private String username;

    public UserNotFoundException(String message) {
        super(message);
    }

    public UserNotFoundException(int userId) {
        super("User not found with ID: " + userId);
        this.userId = userId;
    }

    public UserNotFoundException(String message, String username) {
        super("User not found: " + username + ". " + message);
        this.username = username;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
}
