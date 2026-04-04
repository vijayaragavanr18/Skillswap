package com.skillswap.exchange.models.skills;

import com.skillswap.exchange.enums.SkillCategory;

/**
 * Technical skills like programming, web development, etc.
 */
public class TechnicalSkill extends Skill {

    private String programmingLanguage;
    private String framework;

    public TechnicalSkill() {
        this.category = SkillCategory.TECHNOLOGY;
        this.isActive = true;
    }

    @Override
    public double calculateComplexityScore() {
        // Technical skills are generally more complex
        return complexityScore > 0 ? complexityScore * 1.2 : 7.0;
    }

    @Override
    public int getEstimatedLearningHours() {
        return estimatedLearningHours > 0 ? estimatedLearningHours : 500;
    }

    public String getProgrammingLanguage() { return programmingLanguage; }
    public void setProgrammingLanguage(String programmingLanguage) { this.programmingLanguage = programmingLanguage; }

    public String getFramework() { return framework; }
    public void setFramework(String framework) { this.framework = framework; }
}
