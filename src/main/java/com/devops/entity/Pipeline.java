package com.devops.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "pipelines")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pipeline {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repository_id", nullable = false)
    private GitRepository repository;

    @Builder.Default
    @Column(name = "pipeline_file", nullable = false, length = 100)
    private String pipelineFile = ".devops/pipeline.yml";

    @Builder.Default
    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private PipelineStatus status = PipelineStatus.DRAFT;

    @Builder.Default
    @Column(nullable = false, columnDefinition = "jsonb")
    private String triggers = "{\"branches\":[\"main\"],\"events\":[\"push\"]}";

    @Builder.Default
    @Column(name = "environment_vars", columnDefinition = "jsonb")
    private String environmentVars = "{}";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "last_run_at")
    private ZonedDateTime lastRunAt;

    @OneToMany(mappedBy = "pipeline", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("stageOrder ASC")
    @Builder.Default
    private List<BuildStage> buildStages = new ArrayList<>();

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt = ZonedDateTime.now();

    @Builder.Default
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt = ZonedDateTime.now();

    @PreUpdate
    void onUpdate() {
        this.updatedAt = ZonedDateTime.now();
    }

    public enum PipelineStatus {
        DRAFT, ACTIVE, PAUSED, ARCHIVED
    }
}
