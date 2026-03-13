package com.tasksservice.service;

import com.tasksservice.dto.TaskRequest;
import com.tasksservice.entity.Role;
import com.tasksservice.entity.Task;
import com.tasksservice.entity.TaskStatus;
import com.tasksservice.entity.User;
import com.tasksservice.repository.TaskRepository;
import com.tasksservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    private User assignedUser;

    @BeforeEach
    void setUp() {
        assignedUser = new User();
        assignedUser.setId(10L);
        assignedUser.setName("Regular User");
        assignedUser.setUsername("user");
        assignedUser.setPassword("secret");
        assignedUser.setRole(Role.USER);
    }

    @Test
    void createTaskShouldPersistPendingTask() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Review contract");
        request.setDescription("Review new vendor agreement");
        request.setPriority("HIGH");
        request.setDateTime(LocalDateTime.now().plusDays(1));
        request.setAssignedUserId(10L);

        when(userRepository.findById(10L)).thenReturn(Optional.of(assignedUser));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setId(1L);
            task.setCreatedDate(LocalDateTime.now());
            return task;
        });

        var response = taskService.createTask(request);

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(taskCaptor.capture());
        assertEquals(TaskStatus.PENDING, taskCaptor.getValue().getStatus());
        assertEquals("Review contract", response.getTitle());
        assertEquals("user", response.getAssignedUsername());
    }

    @Test
    void approveTaskShouldFailForNonPendingTask() {
        Task task = new Task();
        task.setId(5L);
        task.setStatus(TaskStatus.APPROVED);
        task.setAssignedUserId(10L);
        task.setTitle("Existing");
        task.setDescription("Already approved");
        task.setPriority("LOW");
        task.setDateTime(LocalDateTime.now().plusDays(1));
        task.setCreatedDate(LocalDateTime.now());

        when(taskRepository.findById(5L)).thenReturn(Optional.of(task));

        assertThrows(ResponseStatusException.class, () -> taskService.approveTask(5L));
    }
}
