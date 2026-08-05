package com.ehsaas.taskbridge.taskbridge.service;

import com.ehsaas.taskbridge.taskbridge.dto.TaskDto;
import com.ehsaas.taskbridge.taskbridge.dto.request.CreateTaskRequest;
import com.ehsaas.taskbridge.taskbridge.entity.Project;
import com.ehsaas.taskbridge.taskbridge.entity.Task;
import com.ehsaas.taskbridge.taskbridge.repository.ProjectRepository;
import com.ehsaas.taskbridge.taskbridge.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    public TaskDto createTask(CreateTaskRequest request) {
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cannot create task: project not found with id: " + request.getProjectId()));

        Task task = new Task();
        task.setProject(project);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());

        Task saved = taskRepository.save(task);
        return toDto(saved);
    }

    public List<TaskDto> listTasks(Long projectId, String status) {
        List<Task> tasks = (status != null)
                ? taskRepository.findByProjectIdAndStatus(projectId, status)
                : taskRepository.findByProjectId(projectId);

        return tasks.stream().map(this::toDto).toList();
    }

    public TaskDto updateTaskStatus(Long taskId, String newStatus) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + taskId));

        task.setStatus(newStatus);
        Task saved = taskRepository.save(task);
        return toDto(saved);
    }

    private TaskDto toDto(Task task) {
        return new TaskDto(
                task.getId(),
                task.getProject().getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}