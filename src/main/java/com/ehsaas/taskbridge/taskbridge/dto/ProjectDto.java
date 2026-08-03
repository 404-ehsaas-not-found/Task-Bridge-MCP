package com.ehsaas.taskbridge.taskbridge.dto;

import java.time.LocalDateTime;

public class ProjectDto {

    private Long id;
    private String name;
    private String description;
    private String githubOwner;
    private String githubRepo;
    private LocalDateTime createdAt;

    public ProjectDto() {}

    public ProjectDto(Long id, String name, String description, String githubOwner, String githubRepo, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.githubOwner = githubOwner;
        this.githubRepo = githubRepo;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGithubOwner() { return githubOwner; }
    public void setGithubOwner(String githubOwner) { this.githubOwner = githubOwner; }

    public String getGithubRepo() { return githubRepo; }
    public void setGithubRepo(String githubRepo) { this.githubRepo = githubRepo; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}