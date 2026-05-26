package com.devops.repository;

import com.devops.entity.GitRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

@org.springframework.stereotype.Repository
public interface GitRepositoryRepository extends JpaRepository<GitRepository, UUID> {

    Optional<GitRepository> findByUrl(String url);

    Page<GitRepository> findByCreatedById(UUID userId, Pageable pageable);

    @Query("SELECT r FROM GitRepository r JOIN FETCH r.createdBy")
    Page<GitRepository> findAllWithCreator(Pageable pageable);

    long countByCreatedById(UUID userId);
}
