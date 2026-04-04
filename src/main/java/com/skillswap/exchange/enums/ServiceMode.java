package com.skillswap.exchange.enums;

/**
 * Service delivery modes.
 */
public enum ServiceMode {
    ONLINE("Online", "\uD83C\uDF10", "Remote session via video/chat"),
    OFFLINE("Offline", "\uD83C\uDFE0", "In-person meeting at a location"),
    HYBRID("Hybrid", "\uD83D\uDD00", "Mix of online and offline");

    private final String displayName;
    private final String icon;
    private final String description;

    ServiceMode(String displayName, String icon, String description) {
        this.displayName = displayName;
        this.icon = icon;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getIcon() { return icon; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return icon + " " + displayName;
    }
}
