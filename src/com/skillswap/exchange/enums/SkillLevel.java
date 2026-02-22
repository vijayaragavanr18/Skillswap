package com.skillswap.exchange.enums;

/**
 * Represents skill proficiency levels with experience-hour ranges and quality multipliers.
 */
public enum SkillLevel {
    BEGINNER("Beginner", 0, 100, 0.8, "\uD83D\uDCD7"),
    INTERMEDIATE("Intermediate", 101, 500, 1.0, "\uD83D\uDCD8"),
    EXPERT("Expert", 501, 2000, 1.3, "\uD83D\uDCD9"),
    MASTER("Master", 2001, Integer.MAX_VALUE, 1.5, "\uD83D\uDCD5");

    private final String displayName;
    private final int minHours;
    private final int maxHours;
    private final double qualityMultiplier;
    private final String badge;

    SkillLevel(String displayName, int minHours, int maxHours, double qualityMultiplier, String badge) {
        this.displayName = displayName;
        this.minHours = minHours;
        this.maxHours = maxHours;
        this.qualityMultiplier = qualityMultiplier;
        this.badge = badge;
    }

    public String getDisplayName() { return displayName; }
    public int getMinHours() { return minHours; }
    public int getMaxHours() { return maxHours; }
    public double getQualityMultiplier() { return qualityMultiplier; }
    public String getBadge() { return badge; }

    /**
     * Determines the SkillLevel based on total experience hours.
     */
    public static SkillLevel fromExperienceHours(int hours) {
        for (SkillLevel lvl : values()) {
            if (hours >= lvl.minHours && hours <= lvl.maxHours) return lvl;
        }
        return MASTER;
    }

    /**
     * Returns the next progression level, or the same level if already MASTER.
     */
    public SkillLevel getNextLevel() {
        int ord = this.ordinal();
        return ord < values().length - 1 ? values()[ord + 1] : this;
    }

    @Override
    public String toString() {
        return badge + " " + displayName;
    }
}
