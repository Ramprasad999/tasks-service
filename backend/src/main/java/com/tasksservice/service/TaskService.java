package com.tasksservice.service;

import com.tasksservice.dto.TaskRequest;
import com.tasksservice.dto.TaskResponse;
import com.tasksservice.entity.Task;
import com.tasksservice.entity.TaskStatus;
import com.tasksservice.entity.User;
import com.tasksservice.repository.TaskRepository;
import com.tasksservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@Service
public class TaskService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskService.class);
    private static final DateTimeFormatter CSV_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public TaskResponse createTask(TaskRequest request) {
        User assignedUser = userRepository.findById(request.getAssignedUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Assigned user not found"));

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDateTime(request.getDateTime());
        task.setAssignedUserId(request.getAssignedUserId());
        task.setStatus(TaskStatus.PENDING);

        return mapToResponse(taskRepository.save(task), assignedUser);
    }

    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll().stream()
                .sorted(Comparator.comparing(Task::getCreatedDate).reversed())
                .map(this::mapToResponse)
                .toList();
    }

    public List<TaskResponse> getTasksByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status).stream()
                .sorted(Comparator.comparing(Task::getDateTime))
                .map(this::mapToResponse)
                .toList();
    }

    public TaskResponse approveTask(Long id) {
        return updateStatus(id, TaskStatus.APPROVED);
    }

    public TaskResponse rejectTask(Long id) {
        return updateStatus(id, TaskStatus.REJECTED);
    }

    public byte[] exportTasksToCsv() {
        StringBuilder csv = new StringBuilder("id,title,description,priority,status,dateTime,assignedUserId,assignedUsername,createdDate\n");
        for (TaskResponse task : getAllTasks()) {
            csv.append(task.getId()).append(',')
                    .append(escape(task.getTitle())).append(',')
                    .append(escape(task.getDescription())).append(',')
                    .append(escape(task.getPriority())).append(',')
                    .append(task.getStatus()).append(',')
                    .append(task.getDateTime().format(CSV_FORMATTER)).append(',')
                    .append(task.getAssignedUserId()).append(',')
                    .append(escape(task.getAssignedUsername())).append(',')
                    .append(task.getCreatedDate().format(CSV_FORMATTER))
                    .append('\n');
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private TaskResponse updateStatus(Long id, TaskStatus targetStatus) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));

        if (task.getStatus() != TaskStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only pending tasks can be updated");
        }

        task.setStatus(targetStatus);
        Task savedTask = taskRepository.save(task);
        LOGGER.info("Notification: Task {} has been {}", savedTask.getId(), targetStatus.name());
        return mapToResponse(savedTask);
    }

    private TaskResponse mapToResponse(Task task) {
        User user = userRepository.findById(task.getAssignedUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Assigned user not found"));
        return mapToResponse(task, user);
    }

    private TaskResponse mapToResponse(Task task, User user) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority(),
                task.getStatus(),
                task.getDateTime(),
                task.getAssignedUserId(),
                user.getUsername(),
                task.getCreatedDate()
        );
    }

    private String escape(String value) {
        String sanitized = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + sanitized + "\"";
    }
}
