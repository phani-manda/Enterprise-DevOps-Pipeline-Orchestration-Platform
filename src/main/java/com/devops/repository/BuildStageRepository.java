package com.devops.repository;

import com.devops.entity.BuildStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BuildStageRepository extends JpaRepository<BuildStage, UUID> {

    List<BuildStage> findByPipelineIdOrderByStageOrderAsc(UUID pipelineId);

    void deleteByPipelineIdAndIdNotIn(UUID pipelineId, List<UUID> stageIds);

    @Modifying
    void deleteByPipelineId(UUID pipelineId);
}
