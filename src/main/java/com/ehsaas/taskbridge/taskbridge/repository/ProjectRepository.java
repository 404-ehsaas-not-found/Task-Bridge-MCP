package com.ehsaas.taskbridge.taskbridge.repository;

import com.ehsaas.taskbridge.taskbridge.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
}