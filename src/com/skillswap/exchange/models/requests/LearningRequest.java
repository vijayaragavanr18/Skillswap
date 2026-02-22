package com.skillswap.exchange.models.requests;

/**
 * A request specifically for learning a skill.
 */
public class LearningRequest extends ServiceRequest {
    private String learningGoal;
    private int desiredHours;

    public String getLearningGoal() { return learningGoal; }
    public void setLearningGoal(String learningGoal) { this.learningGoal = learningGoal; }

    public int getDesiredHours() { return desiredHours; }
    public void setDesiredHours(int desiredHours) { this.desiredHours = desiredHours; }
}
