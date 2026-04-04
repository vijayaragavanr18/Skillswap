package com.skillswap.exchange.models.skills;

import com.skillswap.exchange.enums.SkillCategory;

/**
 * Creative skills like painting, music, photography, etc.
 */
public class CreativeSkill extends Skill {

    private String medium;
    private double portfolioQuality;

    public CreativeSkill() {
        this.category = SkillCategory.ARTS;
        this.isActive = true;
    }

    @Override
    public double calculateComplexityScore() {
        return complexityScore > 0 ? complexityScore * (1.0 + portfolioQuality * 0.1) : 5.0;
    }

    @Override
    public int getEstimatedLearningHours() {
        return estimatedLearningHours > 0 ? estimatedLearningHours : 200;
    }

    public String getMedium() { return medium; }
    public void setMedium(String medium) { this.medium = medium; }

    public double getPortfolioQuality() { return portfolioQuality; }
    public void setPortfolioQuality(double portfolioQuality) { this.portfolioQuality = portfolioQuality; }
}
