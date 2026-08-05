package com.ehsaas.taskbridge.taskbridge.service;

import com.ehsaas.taskbridge.taskbridge.dto.ProjectDto;
import com.ehsaas.taskbridge.taskbridge.dto.request.CreateProjectRequest;
import com.ehsaas.taskbridge.taskbridge.entity.Project;
import com.ehsaas.taskbridge.taskbridge.repository.ProjectRepository;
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
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectService projectService;

    private Project sampleProject;

    @BeforeEach
    void setUp() {
        sampleProject = new Project();
        sampleProject.setId(1L);
        sampleProject.setName("TaskBridge MCP");
        sampleProject.setDescription("Resume project");
        sampleProject.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void createProject_savesAndReturnsDto() {
        CreateProjectRequest request = new CreateProjectRequest();
        request.setName("TaskBridge MCP");
        request.setDescription("Resume project");

        when(projectRepository.save(any(Project.class))).thenReturn(sampleProject);

        ProjectDto result = projectService.createProject(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("TaskBridge MCP");
        verify(projectRepository, times(1)).save(any(Project.class));
    }

    @Test
    void listProjects_returnsAllAsDto() {
        when(projectRepository.findAll()).thenReturn(List.of(sampleProject));

        List<ProjectDto> result = projectService.listProjects();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("TaskBridge MCP");
    }

    @Test
    void getProject_whenExists_returnsDto() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject));

        ProjectDto result = projectService.getProject(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getProject_whenNotFound_throwsException() {
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getProject(999L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("999");
    }
}