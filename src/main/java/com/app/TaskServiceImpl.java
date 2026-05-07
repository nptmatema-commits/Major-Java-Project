package com.app;

import com.app.dto.TaskDTO;
import com.app.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl implements TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<TaskDTO> getAllTasks() {
        return taskRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public List<TaskDTO> getTasksByUser(String username) {
        UserEntity user = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return taskRepository.findByUserId(user.getId()).stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public TaskDTO getTaskById(Long id, String username) {
        Task task = taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        if (!task.getUser().getUsername().equals(username)) {
            throw new ResourceNotFoundException("Task not found for user");
        }
        return mapToDTO(task);
    }

    @Override
    public TaskDTO createTask(TaskDTO taskDTO, String username) {
        UserEntity user = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Task task = mapToEntity(taskDTO);
        task.setUser(user);
        task.setStatus("PENDING");
        return mapToDTO(taskRepository.save(task));
    }

    @Override
    public TaskDTO updateTask(Long id, TaskDTO taskDTO, String username) {
        Task task = taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        if (!task.getUser().getUsername().equals(username)) {
            throw new ResourceNotFoundException("Task not found for user");
        }
        task.setName(taskDTO.getName());
        task.setDescription(taskDTO.getDescription());
        task.setDeadline(taskDTO.getDeadline());
        task.setPriority(taskDTO.getPriority());
        task.setStatus(taskDTO.getStatus());
        task.setRecurring(taskDTO.isRecurring());
        return mapToDTO(taskRepository.save(task));
    }

    @Override
    public void deleteTask(Long id, String username) {
        Task task = taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        if (!task.getUser().getUsername().equals(username)) {
            throw new ResourceNotFoundException("Task not found for user");
        }
        taskRepository.deleteById(id);
    }

    @Override
    public List<TaskDTO> generateRecurring(TaskDTO taskDTO, String username) {
        UserEntity user = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<Task> tasks = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Task t = new Task();
            t.setName(taskDTO.getName() + " (Week " + (i + 1) + ")");
            t.setDescription(taskDTO.getDescription());
            t.setDeadline(taskDTO.getDeadline().plusDays((long) i * 7));
            t.setPriority(taskDTO.getPriority());
            t.setStatus("PENDING");
            t.setRecurring(true);
            t.setUser(user);
            tasks.add(t);
        }
        return taskRepository.saveAll(tasks).stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    private TaskDTO mapToDTO(Task task) {
        TaskDTO dto = new TaskDTO();
        dto.setId(task.getId());
        dto.setName(task.getName());
        dto.setDescription(task.getDescription());
        dto.setDeadline(task.getDeadline());
        dto.setPriority(task.getPriority());
        dto.setStatus(task.getStatus());
        dto.setRecurring(task.isRecurring());
        return dto;
    }

    private Task mapToEntity(TaskDTO dto) {
        Task task = new Task();
        task.setName(dto.getName());
        task.setDescription(dto.getDescription());
        task.setDeadline(dto.getDeadline());
        task.setPriority(dto.getPriority());
        task.setStatus(dto.getStatus());
        task.setRecurring(dto.isRecurring());
        return task;
    }
}
