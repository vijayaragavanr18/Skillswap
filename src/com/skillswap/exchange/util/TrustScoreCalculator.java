package com.skillswap.exchange.util;

import com.skillswap.exchange.models.users.User;

/**
 * Calculates trust scores for users based on multiple factors.
 */
public class TrustScoreCalculator {

    private TrustScoreCalculator() {}

    /**
     * Calculates the overall trust score (0-100) for a user.
     */
    public static int calculateTrustScore(User user) {
        int score = 50; // Base score

        // Factor 1: Completion rate (0-30 points)
        score += (int) (user.getCompletionRate() * 0.3);

        // Factor 2: Average rating (0-20 points)
        score += (int) (user.getAverageRating() * 4);

        // Factor 3: Endorsements (max 20 points)
        score += Math.min(user.getEndorsementCount() * 2, 20);

        // Factor 4: Time on platform (max 10 points)
        score += Math.min(user.getMonthsActive(), 10);

        // Penalty: Disputes (-5 each)
        score -= user.getDisputeCount() * 5;

        // Clamp to 0-100
        return Math.max(0, Math.min(100, score));
    }

    /**
     * Calculates trust score from raw data values.
     */
    public static int calculateTrustScore(double completionRate, double avgRating,
            int endorsements, int monthsActive, int disputes) {
        int score = 50;
        score += (int) (completionRate * 0.3);
        score += (int) (avgRating * 4);
        score += Math.min(endorsements * 2, 20);
        score += Math.min(monthsActive, 10);
        score -= disputes * 5;
        return Math.max(0, Math.min(100, score));
    }
}
