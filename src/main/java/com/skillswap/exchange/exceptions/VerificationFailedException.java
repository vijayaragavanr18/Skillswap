package com.skillswap.exchange.exceptions;

/**
 * Thrown when skill verification fails.
 */
public class VerificationFailedException extends Exception {
    public VerificationFailedException(String message) {
        super(message);
    }

    public VerificationFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
