package com.skillswap.exchange.models.skills;

import com.skillswap.exchange.enums.SkillCategory;

/**
 * Educational skills like tutoring, language teaching, etc.
 */
public class EducationalSkill extends Skill {

    private String subjectArea;
    private String gradeLevel;

    public EducationalSkill() {
        this.category = SkillCategory.EDUCATION;
        this.isActive = true;
    }

    @Override
    public double calculateComplexityScore() {
        return complexityScore > 0 ? complexityScore * 1.1 : 6.0;
    }

    @Override
    public int getEstimatedLearningHours() {
        return estimatedLearningHours > 0 ? estimatedLearningHours : 400;
    }

    public String getSubjectArea() { return subjectArea; }
    public void setSubjectArea(String subjectArea) { this.subjectArea = subjectArea; }

    public String getGradeLevel() { return gradeLevel; }
    public void setGradeLevel(String gradeLevel) { this.gradeLevel = gradeLevel; }
}
