package com.skillswap.exchange.exceptions;

/**
 * Thrown when a referenced skill cannot be found in the system.
 */
public class SkillNotFoundException extends Exception {
    public SkillNotFoundException(String message) {
        super(message);
    }

    public SkillNotFoundException(int skillId) {
        super("Skill not found with ID: " + skillId);
    }
}
