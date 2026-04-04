package com.skillswap.exchange.exceptions;

/**
 * Thrown when a credit transfer operation fails.
 */
public class TransferFailedException extends RuntimeException {
    public TransferFailedException(String message) {
        super(message);
    }

    public TransferFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
