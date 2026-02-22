package com.skillswap.exchange.exceptions;

/**
 * Thrown when an operation requires a completed session but the session is not yet completed.
 */
public class SessionNotCompletedException extends Exception {
    public SessionNotCompletedException(String message) {
        super(message);
    }

    public SessionNotCompletedException(int sessionId) {
        super("Session not completed. Session ID: " + sessionId);
    }
}
