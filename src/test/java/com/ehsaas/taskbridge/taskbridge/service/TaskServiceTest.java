package com.ehsaas.taskbridge.taskbridge.service;

import com.ehsaas.taskbridge.taskbridge.dto.TaskDto;
import com.ehsaas.taskbridge.taskbridge.dto.request.CreateTaskRequest;
import com.ehsaas.taskbridge.taskbridge.entity.Project;
import com.ehsaas.taskbridge.taskbridge.entity.Task;
import com.ehsaas.taskbridge.taskbridge.repository.ProjectRepository;
import com.ehsaas.taskbridge.taskbridge.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private TaskService taskService;

    private Project sampleProject;
    private Task sampleTask;

    @BeforeEach
    void setUp() {
        sampleProject = new Project();
        sampleProject.setId(1L);
        sampleProject.setName("TaskBridge MCP");

        sampleTask = new Task();
        sampleTask.setId(1L);
        sampleTask.setProject(sampleProject);
        sampleTask.setTitle("Write Flyway migration");
        sampleTask.setStatus("TODO");
        sampleTask.setCreatedAt(LocalDateTime.now());
        sampleTask.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void createTask_whenProjectExists_savesAndReturnsDto() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setProjectId(1L);
        request.setTitle("Write Flyway migration");

        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject));
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        TaskDto result = taskService.createTask(request);

        assertThat(result.getTitle()).isEqualTo("Write Flyway migration");
        assertThat(result.getProjectId()).isEqualTo(1L);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void createTask_whenProjectDoesNotExist_throwsException() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setProjectId(999L);
        request.setTitle("Should fail");

        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("999");

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void listTasks_withoutStatusFilter_callsFindByProjectId() {
        when(taskRepository.findByProjectId(1L)).thenReturn(List.of(sampleTask));

        List<TaskDto> result = taskService.listTasks(1L, null);

        assertThat(result).hasSize(1);
        verify(taskRepository).findByProjectId(1L);
        verify(taskRepository, never()).findByProjectIdAndStatus(any(), any());
    }

    @Test
    void listTasks_withStatusFilter_callsFindByProjectIdAndStatus() {
        when(taskRepository.findByProjectIdAndStatus(1L, "TODO")).thenReturn(List.of(sampleTask));

        List<TaskDto> result = taskService.listTasks(1L, "TODO");

        assertThat(result).hasSize(1);
        verify(taskRepository).findByProjectIdAndStatus(1L, "TODO");
    }

    @Test
    void updateTaskStatus_whenTaskExists_updatesAndReturnsDto() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        TaskDto result = taskService.updateTaskStatus(1L, "IN_PROGRESS");

        assertThat(result).isNotNull();
        verify(taskRepository).save(sampleTask);
    }
}