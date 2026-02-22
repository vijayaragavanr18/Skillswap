package com.skillswap.exchange.enums;

/**
 * Booking lifecycle statuses.
 */
public enum BookingStatus {
    PENDING("Pending", "\u23F3", false),
    CONFIRMED("Confirmed", "\u2705", false),
    REJECTED("Rejected", "\u274C", true),
    COMPLETED("Completed", "\u2705", true),
    CANCELLED("Cancelled", "\u274C", true);

    private final String displayName;
    private final String icon;
    private final boolean isFinal;

    BookingStatus(String displayName, String icon, boolean isFinal) {
        this.displayName = displayName;
        this.icon = icon;
        this.isFinal = isFinal;
    }

    public String getDisplayName() { return displayName; }
    public String getIcon() { return icon; }
    public boolean isFinal() { return isFinal; }

    public boolean canTransitionTo(BookingStatus newStatus) {
        if (this.isFinal) return false;
        switch (this) {
            case PENDING: return newStatus == CONFIRMED || newStatus == REJECTED || newStatus == CANCELLED;
            case CONFIRMED: return newStatus == COMPLETED || newStatus == CANCELLED;
            default: return false;
        }
    }

    @Override
    public String toString() {
        return icon + " " + displayName;
    }
}
