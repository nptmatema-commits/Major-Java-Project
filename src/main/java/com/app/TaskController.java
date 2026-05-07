package com.app;

import com.app.dto.TaskDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @GetMapping
    public ResponseEntity<List<TaskDTO>> getTasks(Principal principal) {
        return ResponseEntity.ok(taskService.getTasksByUser(principal.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskDTO> getTaskById(@PathVariable Long id, Principal principal) {
        return ResponseEntity.ok(taskService.getTaskById(id, principal.getName()));
    }

    @PostMapping
    public ResponseEntity<TaskDTO> createTask(@Valid @RequestBody TaskDTO taskDTO, Principal principal) {
        return ResponseEntity.ok(taskService.createTask(taskDTO, principal.getName()));
    }

    @PostMapping("/recurring")
    public ResponseEntity<List<TaskDTO>> createRecurring(@Valid @RequestBody TaskDTO taskDTO, Principal principal) {
        return ResponseEntity.ok(taskService.generateRecurring(taskDTO, principal.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDTO> updateTask(@PathVariable Long id, @Valid @RequestBody TaskDTO taskDTO, Principal principal) {
        return ResponseEntity.ok(taskService.updateTask(id, taskDTO, principal.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id, Principal principal) {
        taskService.deleteTask(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
