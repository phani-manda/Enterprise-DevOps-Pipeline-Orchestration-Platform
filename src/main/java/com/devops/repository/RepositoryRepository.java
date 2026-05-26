package com.devops.repository;

import com.devops.entity.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositoryRepository extends JpaRepository<Repository, UUID> {

    Optional<Repository> findByUrl(String url);

    Page<Repository> findByCreatedById(UUID userId, Pageable pageable);

    @Query("SELECT r FROM Repository r JOIN FETCH r.createdBy")
    Page<Repository> findAllWithCreator(Pageable pageable);

    long countByCreatedById(UUID userId);
}
