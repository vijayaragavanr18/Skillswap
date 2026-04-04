package com.skillswap.exchange.enums;

/**
 * Represents skill categories with display metadata and demand multipliers.
 * Each category has a demand multiplier that affects credit calculations.
 */
public enum SkillCategory {
    TECHNOLOGY("Technology", "\uD83D\uDCBB", 1.2, new String[]{"Coding", "Design", "DevOps", "Data Science"}),
    ARTS("Arts", "\uD83C\uDFA8", 1.0, new String[]{"Painting", "Music", "Photography", "Writing"}),
    EDUCATION("Education", "\uD83D\uDCDA", 1.1, new String[]{"Math", "Science", "Language", "Tutoring"}),
    HEALTH("Health", "\uD83D\uDCAA", 1.3, new String[]{"Fitness", "Yoga", "Nutrition", "Wellness"}),
    FINANCE("Finance", "\uD83D\uDCB0", 1.4, new String[]{"Tax", "Investing", "Budgeting", "Accounting"}),
    SERVICES("Services", "\uD83D\uDD27", 0.9, new String[]{"Cooking", "Gardening", "Repair", "Pet Care"});

    private final String displayName;
    private final String emoji;
    private final double demandMultiplier;
    private final String[] popularSkills;

    SkillCategory(String displayName, String emoji, double demandMultiplier, String[] popularSkills) {
        this.displayName = displayName;
        this.emoji = emoji;
        this.demandMultiplier = demandMultiplier;
        this.popularSkills = popularSkills;
    }

    public String getDisplayName() { return displayName; }
    public String getEmoji() { return emoji; }
    public double getDemandMultiplier() { return demandMultiplier; }
    public String[] getPopularSkills() { return popularSkills; }

    /**
     * Calculates base credits for a given duration in minutes.
     */
    public int calculateBaseCredits(int minutes) {
        return (int) Math.ceil((minutes / 60.0) * demandMultiplier);
    }

    /**
     * Returns true if the category is in high demand (multiplier >= 1.2).
     */
    public boolean isHighDemand() {
        return demandMultiplier >= 1.2;
    }

    @Override
    public String toString() {
        return emoji + " " + displayName;
    }
}
