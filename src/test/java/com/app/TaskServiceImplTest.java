package com.app;

import com.app.dto.TaskDTO;
import com.app.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private UserEntity mockUser;
    private Task mockTask;
    private TaskDTO mockTaskDTO;

    @BeforeEach
    void setUp() {
        mockUser = new UserEntity();
        mockUser.setId(1L);
        mockUser.setUsername("testuser");

        mockTask = new Task();
        mockTask.setId(1L);
        mockTask.setName("Test Task");
        mockTask.setDeadline(LocalDateTime.now().plusDays(1));
        mockTask.setUser(mockUser);

        mockTaskDTO = new TaskDTO();
        mockTaskDTO.setName("Test Task");
        mockTaskDTO.setDeadline(LocalDateTime.now().plusDays(1));
    }

    @Test
    void createTask_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(mockUser));
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);

        TaskDTO result = taskService.createTask(mockTaskDTO, "testuser");

        assertNotNull(result);
        assertEquals("Test Task", result.getName());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void createTask_UserNotFound() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            taskService.createTask(mockTaskDTO, "unknown");
        });
    }

    @Test
    void getTaskById_Success() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));

        TaskDTO result = taskService.getTaskById(1L, "testuser");

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getTaskById_WrongUser() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(mockTask));

        assertThrows(ResourceNotFoundException.class, () -> {
            taskService.getTaskById(1L, "wronguser");
        });
    }
}
