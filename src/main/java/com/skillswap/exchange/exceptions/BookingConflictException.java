package com.skillswap.exchange.exceptions;

/**
 * Thrown when a booking conflict is detected (double-booking a time slot).
 */
public class BookingConflictException extends RuntimeException {
    private String conflictingSlot;

    public BookingConflictException(String message) {
        super(message);
    }

    public BookingConflictException(String message, String conflictingSlot) {
        super("Slot already booked: " + conflictingSlot + ". " + message);
        this.conflictingSlot = conflictingSlot;
    }

    public String getConflictingSlot() { return conflictingSlot; }
}
