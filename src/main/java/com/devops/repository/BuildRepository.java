package com.devops.repository;

import com.devops.entity.Build;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BuildRepository extends JpaRepository<Build, UUID> {

    @Query("SELECT b FROM Build b JOIN FETCH b.pipeline p JOIN FETCH p.repository")
    Page<Build> findAllWithPipeline(Pageable pageable);

    @Query("SELECT b FROM Build b JOIN FETCH b.pipeline p JOIN FETCH p.repository WHERE b.id = :id")
    java.util.Optional<Build> findByIdWithPipeline(UUID id);

    Page<Build> findByPipelineId(UUID pipelineId, Pageable pageable);

    Page<Build> findByTriggeredById(UUID userId, Pageable pageable);

    List<Build> findByStatus(Build.BuildStatus status);

    @Query("SELECT COUNT(b) FROM Build b WHERE b.status = 'FAILED' AND b.createdAt >= CURRENT_DATE")
    long countFailedBuildsToday();

    long count();

    long countByStatus(Build.BuildStatus status);

    @Query("SELECT COALESCE(AVG(b.durationMs), 0) FROM Build b WHERE b.durationMs IS NOT NULL")
    long averageBuildDuration();
}
