package at.fhj.taskflow.model;

import java.time.LocalDateTime;

public class StatusChange {
    private int id;
    private int taskId;
    private Status oldStatus;
    private Status newStatus;
    private LocalDateTime changedAt;

    public StatusChange() {}

    public StatusChange(
            int id, int taskId, Status oldStatus, Status newStatus, LocalDateTime changedAt) {
        this.id = id;
        this.taskId = taskId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedAt = changedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public Status getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(Status oldStatus) {
        this.oldStatus = oldStatus;
    }

    public Status getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(Status newStatus) {
        this.newStatus = newStatus;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
