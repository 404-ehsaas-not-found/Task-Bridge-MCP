package com.ehsaas.taskbridge.taskbridge.service;

import com.ehsaas.taskbridge.taskbridge.dto.ProjectDto;
import com.ehsaas.taskbridge.taskbridge.dto.request.CreateProjectRequest;
import com.ehsaas.taskbridge.taskbridge.entity.Project;
import com.ehsaas.taskbridge.taskbridge.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public ProjectDto createProject(CreateProjectRequest request) {
        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setGithubOwner(request.getGithubOwner());
        project.setGithubRepo(request.getGithubRepo());

        Project saved = projectRepository.save(project);
        return toDto(saved);
    }

    public List<ProjectDto> listProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public ProjectDto getProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + id));
        return toDto(project);
    }

    private ProjectDto toDto(Project project) {
        return new ProjectDto(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getGithubOwner(),
                project.getGithubRepo(),
                project.getCreatedAt()
        );
    }
}