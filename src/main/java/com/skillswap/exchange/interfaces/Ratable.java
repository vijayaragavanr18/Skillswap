package com.skillswap.exchange.interfaces;

import com.skillswap.exchange.models.users.User;
import com.skillswap.exchange.models.verification.Endorsement;
import java.util.List;

/**
 * Defines the contract for entities that can be rated and reviewed.
 */
public interface Ratable {
    void addRating(User rater, int stars, String review);
    double getAverageRating();
    List<String> getReviews();
}
