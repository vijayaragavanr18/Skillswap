package com.skillswap.exchange.interfaces;

import com.skillswap.exchange.models.users.User;

/**
 * Defines the contract for entities that can be verified through endorsements and tests.
 */
public interface Verifiable {
    void requestVerification();
    boolean passVerificationTest();
    void addEndorsement(User endorser, String comment);
    int getTrustScore();
}
