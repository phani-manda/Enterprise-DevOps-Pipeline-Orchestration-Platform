package com.devops.repository;

import com.devops.entity.StageExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StageExecutionRepository extends JpaRepository<StageExecution, UUID> {

    List<StageExecution> findByBuildIdOrderByStageStageOrderAsc(UUID buildId);

    List<StageExecution> findByBuildIdAndStatus(UUID buildId, StageExecution.ExecutionStatus status);

    void deleteByBuildId(UUID buildId);
}
