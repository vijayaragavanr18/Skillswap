package com.skillswap.exchange.exceptions;

/**
 * Thrown when a session completion operation fails.
 */
public class SessionCompletionException extends RuntimeException {
    public SessionCompletionException(String message) {
        super(message);
    }

    public SessionCompletionException(String message, Throwable cause) {
        super(message, cause);
    }
}
