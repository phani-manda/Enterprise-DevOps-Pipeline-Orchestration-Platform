package com.devops.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "build_stages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuildStage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pipeline_id", nullable = false)
    private Pipeline pipeline;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "stage_order", nullable = false)
    private Integer stageOrder;

    @Builder.Default
    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private StageType type = StageType.BUILD;

    @Builder.Default
    @Column(nullable = false, columnDefinition = "jsonb")
    private String commands = "[]";

    @Builder.Default
    @Column(name = "timeout_seconds", nullable = false)
    private Integer timeoutSeconds = 600;

    @Builder.Default
    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt = ZonedDateTime.now();

    public enum StageType {
        BUILD, TEST, PACKAGE, DEPLOY, CUSTOM
    }
}
