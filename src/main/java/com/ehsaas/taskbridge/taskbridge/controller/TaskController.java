package com.ehsaas.taskbridge.taskbridge.controller;

import com.ehsaas.taskbridge.taskbridge.dto.TaskDto;
import com.ehsaas.taskbridge.taskbridge.dto.request.CreateTaskRequest;
import com.ehsaas.taskbridge.taskbridge.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskDto> createTask(@Valid @RequestBody CreateTaskRequest request) {
        TaskDto created = taskService.createTask(request);
        return ResponseEntity.status(201).body(created);
    }

    @GetMapping
    public ResponseEntity<List<TaskDto>> listTasks(
            @RequestParam Long projectId,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(taskService.listTasks(projectId, status));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskDto> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String newStatus = body.get("status");
        return ResponseEntity.ok(taskService.updateTaskStatus(id, newStatus));
    }
}