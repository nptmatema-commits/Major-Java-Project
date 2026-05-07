package com.app;

import com.app.dto.TaskDTO;
import java.util.List;

public interface TaskService {
    List<TaskDTO> getAllTasks();
    List<TaskDTO> getTasksByUser(String username);
    TaskDTO getTaskById(Long id, String username);
    TaskDTO createTask(TaskDTO taskDTO, String username);
    TaskDTO updateTask(Long id, TaskDTO taskDTO, String username);
    void deleteTask(Long id, String username);
    List<TaskDTO> generateRecurring(TaskDTO taskDTO, String username);
}
