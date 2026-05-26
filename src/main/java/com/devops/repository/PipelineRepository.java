package com.devops.repository;

import com.devops.entity.Pipeline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PipelineRepository extends JpaRepository<Pipeline, UUID> {

    @Query("SELECT p FROM Pipeline p JOIN FETCH p.repository JOIN FETCH p.createdBy")
    Page<Pipeline> findAllWithDetails(Pageable pageable);

    @Query("SELECT p FROM Pipeline p JOIN FETCH p.repository JOIN FETCH p.createdBy WHERE p.id = :id")
    Optional<Pipeline> findByIdWithDetails(UUID id);

    Page<Pipeline> findByCreatedById(UUID userId, Pageable pageable);

    Page<Pipeline> findByRepositoryId(UUID repositoryId, Pageable pageable);

    List<Pipeline> findByStatus(Pipeline.PipelineStatus status);

    long countByStatus(Pipeline.PipelineStatus status);

    long count();
}
