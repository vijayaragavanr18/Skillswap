package com.skillswap.exchange.models.skills;

import com.skillswap.exchange.enums.SkillCategory;

/**
 * Practical skills like cooking, gardening, home repair, etc.
 */
public class PracticalSkill extends Skill {

    private boolean requiresTools;
    private String safetyLevel;

    public PracticalSkill() {
        this.category = SkillCategory.SERVICES;
        this.isActive = true;
    }

    @Override
    public double calculateComplexityScore() {
        double base = complexityScore > 0 ? complexityScore : 3.0;
        return requiresTools ? base * 1.1 : base;
    }

    @Override
    public int getEstimatedLearningHours() {
        return estimatedLearningHours > 0 ? estimatedLearningHours : 100;
    }

    public boolean isRequiresTools() { return requiresTools; }
    public void setRequiresTools(boolean requiresTools) { this.requiresTools = requiresTools; }

    public String getSafetyLevel() { return safetyLevel; }
    public void setSafetyLevel(String safetyLevel) { this.safetyLevel = safetyLevel; }
}
