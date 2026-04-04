package com.skillswap.exchange.enums;

/**
 * Service request lifecycle statuses.
 */
public enum RequestStatus {
    OPEN("Open", "\uD83D\uDFE2", false),
    MATCHED("Matched", "\uD83D\uDD17", false),
    IN_PROGRESS("In Progress", "\uD83D\uDD04", false),
    COMPLETED("Completed", "\u2705", true),
    EXPIRED("Expired", "\u23F3", true),
    CANCELLED("Cancelled", "\u274C", true);

    private final String displayName;
    private final String icon;
    private final boolean isFinal;

    RequestStatus(String displayName, String icon, boolean isFinal) {
        this.displayName = displayName;
        this.icon = icon;
        this.isFinal = isFinal;
    }

    public String getDisplayName() { return displayName; }
    public String getIcon() { return icon; }
    public boolean isFinal() { return isFinal; }

    public boolean canTransitionTo(RequestStatus newStatus) {
        if (this.isFinal) return false;
        switch (this) {
            case OPEN: return newStatus == MATCHED || newStatus == EXPIRED || newStatus == CANCELLED;
            case MATCHED: return newStatus == IN_PROGRESS || newStatus == CANCELLED;
            case IN_PROGRESS: return newStatus == COMPLETED || newStatus == CANCELLED;
            default: return false;
        }
    }

    @Override
    public String toString() {
        return icon + " " + displayName;
    }
}
