package com.skillswap.exchange.models.sessions;

/**
 * A task-completion based session.
 */
public class TaskCompletion extends Session {
    private String taskDescription;
    private String deliverables;
    private boolean isDelivered;

    public String getTaskDescription() { return taskDescription; }
    public void setTaskDescription(String taskDescription) { this.taskDescription = taskDescription; }

    public String getDeliverables() { return deliverables; }
    public void setDeliverables(String deliverables) { this.deliverables = deliverables; }

    public boolean isDelivered() { return isDelivered; }
    public void setDelivered(boolean delivered) { isDelivered = delivered; }
}
