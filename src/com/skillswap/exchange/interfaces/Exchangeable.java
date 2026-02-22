package com.skillswap.exchange.interfaces;

import com.skillswap.exchange.models.users.User;

/**
 * Defines the contract for entities that can participate in skill exchanges.
 */
public interface Exchangeable {
    void proposeExchange(User otherParty);
    boolean acceptExchange();
    void rejectExchange(String reason);
    void completeExchange();
}
