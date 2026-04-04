package com.skillswap.exchange.enums;

/**
 * Types of skill exchanges supported by the platform.
 */
public enum ExchangeType {
    ONE_ON_ONE("One-on-One", 1, "Direct exchange between two users"),
    GROUP("Group", 10, "Group skill-sharing session"),
    WORKSHOP("Workshop", 25, "Structured workshop with materials"),
    TASK_BASED("Task-Based", 1, "Completion of a specific task");

    private final String displayName;
    private final int maxParticipants;
    private final String description;

    ExchangeType(String displayName, int maxParticipants, String description) {
        this.displayName = displayName;
        this.maxParticipants = maxParticipants;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public int getMaxParticipants() { return maxParticipants; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return displayName;
    }
}
