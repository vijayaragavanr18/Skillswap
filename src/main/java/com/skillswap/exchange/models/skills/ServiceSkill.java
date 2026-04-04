package com.skillswap.exchange.models.skills;

import com.skillswap.exchange.enums.SkillCategory;

/**
 * Service-oriented skills like pet care, cleaning, etc.
 */
public class ServiceSkill extends Skill {

    private boolean requiresTravel;
    private int urgencyFactor;

    public ServiceSkill() {
        this.category = SkillCategory.SERVICES;
        this.isActive = true;
    }

    @Override
    public double calculateComplexityScore() {
        double base = complexityScore > 0 ? complexityScore : 3.0;
        return base * (1.0 + urgencyFactor * 0.05);
    }

    @Override
    public int getEstimatedLearningHours() {
        return estimatedLearningHours > 0 ? estimatedLearningHours : 80;
    }

    public boolean isRequiresTravel() { return requiresTravel; }
    public void setRequiresTravel(boolean requiresTravel) { this.requiresTravel = requiresTravel; }

    public int getUrgencyFactor() { return urgencyFactor; }
    public void setUrgencyFactor(int urgencyFactor) { this.urgencyFactor = urgencyFactor; }
}
