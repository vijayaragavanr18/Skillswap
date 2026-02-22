package com.skillswap.exchange.exceptions;

/**
 * Thrown when a user does not have enough time credits to complete an operation.
 */
public class InsufficientTimeCreditsException extends Exception {
    private int required;
    private int available;

    public InsufficientTimeCreditsException(String message) {
        super(message);
    }

    public InsufficientTimeCreditsException(int required, int available) {
        super("Insufficient credits. Required: " + required + ", Available: " + available);
        this.required = required;
        this.available = available;
    }

    public int getRequired() { return required; }
    public int getAvailable() { return available; }
    public int getShortfall() { return required - available; }
}
