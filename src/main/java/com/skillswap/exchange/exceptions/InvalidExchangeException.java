package com.skillswap.exchange.exceptions;

/**
 * Thrown when an invalid exchange operation is attempted.
 */
public class InvalidExchangeException extends Exception {
    public InvalidExchangeException(String message) {
        super(message);
    }

    public InvalidExchangeException(String message, Throwable cause) {
        super(message, cause);
    }
}
