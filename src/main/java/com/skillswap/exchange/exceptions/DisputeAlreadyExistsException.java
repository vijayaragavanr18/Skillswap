package com.skillswap.exchange.exceptions;

/**
 * Thrown when a dispute already exists for a given session.
 */
public class DisputeAlreadyExistsException extends Exception {
    public DisputeAlreadyExistsException(String message) {
        super(message);
    }

    public DisputeAlreadyExistsException(int sessionId) {
        super("A dispute already exists for session ID: " + sessionId);
    }
}
