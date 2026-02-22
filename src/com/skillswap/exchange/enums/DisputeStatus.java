package com.skillswap.exchange.enums;

/**
 * Dispute resolution statuses.
 */
public enum DisputeStatus {
    RAISED("Raised", "\uD83D\uDCE2", false),
    UNDER_REVIEW("Under Review", "\uD83D\uDD0D", false),
    RESOLVED("Resolved", "\u2705", true),
    CLOSED("Closed", "\uD83D\uDD12", true);

    private final String displayName;
    private final String icon;
    private final boolean isFinal;

    DisputeStatus(String displayName, String icon, boolean isFinal) {
        this.displayName = displayName;
        this.icon = icon;
        this.isFinal = isFinal;
    }

    public String getDisplayName() { return displayName; }
    public String getIcon() { return icon; }
    public boolean isFinal() { return isFinal; }

    public boolean canTransitionTo(DisputeStatus newStatus) {
        if (this.isFinal) return false;
        switch (this) {
            case RAISED: return newStatus == UNDER_REVIEW || newStatus == CLOSED;
            case UNDER_REVIEW: return newStatus == RESOLVED || newStatus == CLOSED;
            default: return false;
        }
    }

    @Override
    public String toString() {
        return icon + " " + displayName;
    }
}
