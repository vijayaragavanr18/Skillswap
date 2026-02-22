package com.skillswap.exchange.util;

import com.skillswap.exchange.enums.SkillCategory;
import com.skillswap.exchange.enums.SkillLevel;

/**
 * Final utility class for time-credit calculations.
 * Cannot be extended (final class). Constructor is private (utility class pattern).
 */
public final class TimeCalculator {

    public static final double TAX_RATE = 0.18;
    public static final int MAX_CREDIT_LIMIT = 1000;
    public static final int INITIAL_WELCOME_CREDITS = 10;

    private TimeCalculator() {
        // Prevent instantiation
    }

    /**
     * Calculates credits from raw minutes.
     */
    public static int calculateCredits(int minutes) {
        return (int) Math.ceil(minutes / 60.0);
    }

    /**
     * Calculates session credits factoring in category demand and skill level quality multipliers.
     */
    /**
     * Simple credit calculation from duration only.
     */
    public static int calculateSessionCredits(int durationMinutes) {
        return calculateCredits(durationMinutes);
    }

    public static int calculateSessionCredits(int durationMinutes, SkillCategory category, SkillLevel level) {
        int baseCredits = calculateCredits(durationMinutes);
        double demandMultiplier = category.getDemandMultiplier();
        double qualityMultiplier = level.getQualityMultiplier();
        return (int) Math.ceil(baseCredits * demandMultiplier * qualityMultiplier);
    }

    /**
     * Calculates credits with a simple category multiplier.
     */
    public static int calculateCategoryCredits(int minutes, SkillCategory category) {
        return category.calculateBaseCredits(minutes);
    }
}
