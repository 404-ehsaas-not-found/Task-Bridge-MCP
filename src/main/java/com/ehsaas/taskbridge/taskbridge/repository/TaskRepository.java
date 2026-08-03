package com.ehsaas.taskbridge.taskbridge.repository;

import com.ehsaas.taskbridge.taskbridge.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectId(Long projectId);

    List<Task> findByProjectIdAndStatus(Long projectId, String status);
}