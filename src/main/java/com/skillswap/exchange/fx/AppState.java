package com.skillswap.exchange.fx;

import com.skillswap.exchange.models.users.User;

/**
 * Application-wide session state singleton.
 * Holds the currently logged-in user and navigation state.
 */
public class AppState {
    private static AppState instance;

    // The current logged-in user ID (mock = 1 until login screen is added)
    private int currentUserId = 1;
    private String currentUserName = "John Doe";
    private String currentUserEmail = "john.doe@example.com";
    private double currentBalance = 12.5;

    private AppState() {}

    public static AppState getInstance() {
        if (instance == null) instance = new AppState();
        return instance;
    }

    public int getCurrentUserId() { return currentUserId; }
    public String getCurrentUserName() { return currentUserName; }
    public String getCurrentUserEmail() { return currentUserEmail; }
    public double getCurrentBalance() { return currentBalance; }

    public void setCurrentUser(int id, String name, String email) {
        this.currentUserId = id;
        this.currentUserName = name;
        this.currentUserEmail = email;
    }

    public void setCurrentBalance(double balance) {
        this.currentBalance = balance;
    }
}
