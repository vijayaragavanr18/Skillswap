package com.skillswap.exchange.models.requests;

/**
 * A request for completion of a specific task.
 */
public class TaskRequest extends ServiceRequest {
    private String taskDetails;
    private String deliverables;
    private int estimatedMinutes;

    public String getTaskDetails() { return taskDetails; }
    public void setTaskDetails(String taskDetails) { this.taskDetails = taskDetails; }

    public String getDeliverables() { return deliverables; }
    public void setDeliverables(String deliverables) { this.deliverables = deliverables; }

    public int getEstimatedMinutes() { return estimatedMinutes; }
    public void setEstimatedMinutes(int estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }
}
