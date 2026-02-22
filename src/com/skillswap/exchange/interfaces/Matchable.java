package com.skillswap.exchange.interfaces;

import com.skillswap.exchange.models.requests.ServiceRequest;
import com.skillswap.exchange.models.offerings.SkillOffering;
import java.util.List;

/**
 * Defines the contract for matchable entities (requests <-> offerings).
 */
public interface Matchable {
    double calculateMatchScore(ServiceRequest request);
    List<SkillOffering> findMatches(ServiceRequest request);
    boolean meetsRequirements(ServiceRequest request);
}
