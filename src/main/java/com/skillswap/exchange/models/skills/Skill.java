package com.skillswap.exchange.models.skills;

import com.skillswap.exchange.enums.SkillCategory;

/**
 * Abstract base class for all skill types.
 */
public abstract class Skill {
    protected int skillId;
    protected String skillName;
    protected SkillCategory category;
    protected String description;
    protected double complexityScore;
    protected int estimatedLearningHours;
    protected boolean isActive;

    /**
     * Calculates the complexity score specific to this skill type.
     */
    public abstract double calculateComplexityScore();

    /**
     * Returns estimated hours to learn this skill.
     */
    public abstract int getEstimatedLearningHours();

    // Getters and Setters
    public int getSkillId() { return skillId; }
    public void setSkillId(int skillId) { this.skillId = skillId; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public SkillCategory getCategory() { return category; }
    public void setCategory(SkillCategory category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public void setComplexityScore(double complexityScore) { this.complexityScore = complexityScore; }

    public void setEstimatedLearningHoursValue(int hours) { this.estimatedLearningHours = hours; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    @Override
    public String toString() {
        return category.getEmoji() + " " + skillName + " (Complexity: " + complexityScore + ")";
    }
}
