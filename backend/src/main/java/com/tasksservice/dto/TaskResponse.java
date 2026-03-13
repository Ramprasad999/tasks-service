package com.tasksservice.dto;

import com.tasksservice.entity.TaskStatus;

import java.time.LocalDateTime;

public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private String priority;
    private TaskStatus status;
    private LocalDateTime dateTime;
    private Long assignedUserId;
    private String assignedUsername;
    private LocalDateTime createdDate;

    public TaskResponse(Long id, String title, String description, String priority, TaskStatus status,
                        LocalDateTime dateTime, Long assignedUserId, String assignedUsername, LocalDateTime createdDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.dateTime = dateTime;
        this.assignedUserId = assignedUserId;
        this.assignedUsername = assignedUsername;
        this.createdDate = createdDate;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public Long getAssignedUserId() {
        return assignedUserId;
    }

    public String getAssignedUsername() {
        return assignedUsername;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }
}
