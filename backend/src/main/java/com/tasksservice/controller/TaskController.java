package com.tasksservice.controller;

import com.tasksservice.dto.TaskRequest;
import com.tasksservice.dto.TaskResponse;
import com.tasksservice.entity.TaskStatus;
import com.tasksservice.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public TaskResponse createTask(@Valid @RequestBody TaskRequest request) {
        return taskService.createTask(request);
    }

    @GetMapping
    public List<TaskResponse> getAllTasks() {
        return taskService.getAllTasks();
    }

    @GetMapping("/pending")
    public List<TaskResponse> getPendingTasks() {
        return taskService.getTasksByStatus(TaskStatus.PENDING);
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public TaskResponse approveTask(@PathVariable Long id) {
        return taskService.approveTask(id);
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public TaskResponse rejectTask(@PathVariable Long id) {
        return taskService.rejectTask(id);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportTasks() {
        byte[] body = taskService.exportTasksToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("tasks.csv").build().toString())
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(body);
    }
}
