package com.skillswap.exchange.enums;

/**
 * User verification levels based on endorsements and certifications.
 */
public enum VerificationLevel {
    UNVERIFIED("Unverified", "\u2753", 0, "No verification"),
    PEER_ENDORSED("Peer Endorsed", "\uD83D\uDC4D", 3, "Endorsed by 3+ users"),
    CERTIFIED("Certified", "\uD83D\uDCDC", 5, "Holds relevant certifications"),
    EXPERT_VERIFIED("Expert Verified", "\u2705", 10, "Verified by platform experts");

    private final String displayName;
    private final String icon;
    private final int minEndorsements;
    private final String criteria;

    VerificationLevel(String displayName, String icon, int minEndorsements, String criteria) {
        this.displayName = displayName;
        this.icon = icon;
        this.minEndorsements = minEndorsements;
        this.criteria = criteria;
    }

    public String getDisplayName() { return displayName; }
    public String getIcon() { return icon; }
    public int getMinEndorsements() { return minEndorsements; }
    public String getCriteria() { return criteria; }

    /**
     * Determines the verification level based on endorsement count.
     */
    public static VerificationLevel fromEndorsementCount(int count) {
        if (count >= EXPERT_VERIFIED.minEndorsements) return EXPERT_VERIFIED;
        if (count >= CERTIFIED.minEndorsements) return CERTIFIED;
        if (count >= PEER_ENDORSED.minEndorsements) return PEER_ENDORSED;
        return UNVERIFIED;
    }

    @Override
    public String toString() {
        return icon + " " + displayName;
    }
}
