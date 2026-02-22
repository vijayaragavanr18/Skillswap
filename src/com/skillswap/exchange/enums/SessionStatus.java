package com.skillswap.exchange.enums;

/**
 * Session lifecycle statuses with transition rules and metadata.
 */
public enum SessionStatus {
    SCHEDULED("Scheduled", "\u23F0", false, false),
    IN_PROGRESS("In Progress", "\uD83D\uDD04", true, false),
    COMPLETED("Completed", "\u2705", true, true),
    CANCELLED("Cancelled", "\u274C", false, true),
    DISPUTED("Disputed", "\u26A0\uFE0F", true, false),
    NO_SHOW("No Show", "\uD83D\uDC7B", false, true);

    private final String displayName;
    private final String icon;
    private final boolean creditsProcessed;
    private final boolean isFinal;

    SessionStatus(String displayName, String icon, boolean creditsProcessed, boolean isFinal) {
        this.displayName = displayName;
        this.icon = icon;
        this.creditsProcessed = creditsProcessed;
        this.isFinal = isFinal;
    }

    public String getDisplayName() { return displayName; }
    public String getIcon() { return icon; }
    public boolean isCreditsProcessed() { return creditsProcessed; }
    public boolean isFinal() { return isFinal; }

    /**
     * Validates whether a transition from this status to the given new status is allowed.
     */
    public boolean canTransitionTo(SessionStatus newStatus) {
        if (this.isFinal) return false;
        switch (this) {
            case SCHEDULED:
                return newStatus == IN_PROGRESS || newStatus == CANCELLED || newStatus == NO_SHOW;
            case IN_PROGRESS:
                return newStatus == COMPLETED || newStatus == DISPUTED;
            case DISPUTED:
                return newStatus == COMPLETED || newStatus == CANCELLED;
            default:
                return false;
        }
    }

    @Override
    public String toString() {
        return icon + " " + displayName;
    }
}
