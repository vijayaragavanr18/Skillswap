package com.skillswap.exchange.util;

import com.skillswap.exchange.models.offerings.SkillOffering;
import com.skillswap.exchange.models.requests.ServiceRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements the matching algorithm to pair service requests with skill offerings.
 */
public class MatchingAlgorithm {

    private MatchingAlgorithm() {}

    /**
     * Calculates a match score between a request and an offering.
     * Score is 0-100 based on multiple weighted factors.
     */
    public static double calculateMatchScore(ServiceRequest request, SkillOffering offering,
            double providerTrustScore, double providerCompletionRate, String providerSkillLevel) {
        double score = 0;

        // 30% - Skill level match
        score += calculateSkillLevelScore(request.getPreferredSkillLevel(), providerSkillLevel) * 0.3;

        // 30% - Rating score (rating out of 5, scaled to 100)
        score += offering.getAverageRating() * 20 * 0.3;

        // 20% - Trust score
        score += providerTrustScore * 0.2;

        // 20% - Completion rate
        score += providerCompletionRate * 0.2;

        return Math.min(100, score);
    }

    /**
     * Calculates skill level compatibility score (0-100).
     */
    private static double calculateSkillLevelScore(String requestedLevel, String providerLevel) {
        if (requestedLevel == null || providerLevel == null) return 50;
        if (requestedLevel.equalsIgnoreCase(providerLevel)) return 100;

        int requestedOrd = levelOrdinal(requestedLevel);
        int providerOrd = levelOrdinal(providerLevel);

        if (providerOrd >= requestedOrd) {
            return 100 - (providerOrd - requestedOrd) * 10;
        } else {
            return Math.max(0, 100 - (requestedOrd - providerOrd) * 30);
        }
    }

    private static int levelOrdinal(String level) {
        switch (level.toUpperCase()) {
            case "BEGINNER": return 0;
            case "INTERMEDIATE": return 1;
            case "EXPERT": return 2;
            case "MASTER": return 3;
            default: return 1;
        }
    }

    /**
     * Overloaded: Calculates match score from raw numeric factors.
     * @param skillLevelScore 0-100 scale
     * @param rating 0-5 scale
     * @param trustScore 0-100 scale
     * @param completionRate 0-100 scale
     */
    public static double calculateMatchScore(double skillLevelScore, double rating,
                                              double trustScore, double completionRate) {
        double score = 0;
        score += skillLevelScore * 0.3;
        score += rating * 20 * 0.3;
        score += trustScore * 0.2;
        score += completionRate * 0.2;
        return Math.min(100, score);
    }

    /**
     * Sorts offerings by match score descending.
     */
    public static List<SkillOffering> rankByScore(List<SkillOffering> offerings) {
        List<SkillOffering> sorted = new ArrayList<>(offerings);
        sorted.sort((o1, o2) -> Double.compare(o2.getMatchScore(), o1.getMatchScore()));
        return sorted;
    }
}
