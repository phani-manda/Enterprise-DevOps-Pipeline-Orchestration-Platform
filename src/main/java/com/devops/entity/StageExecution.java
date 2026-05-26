package com.devops.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "stage_executions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "build_id", nullable = false)
    private Build build;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    private BuildStage stage;

    @Builder.Default
    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private ExecutionStatus status = ExecutionStatus.PENDING;

    @Column(name = "started_at")
    private ZonedDateTime startedAt;

    @Column(name = "finished_at")
    private ZonedDateTime finishedAt;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Builder.Default
    @Column(nullable = false)
    private Integer attempt = 1;

    @Column(name = "exit_code")
    private Integer exitCode;

    @Column(name = "output_log", columnDefinition = "TEXT")
    private String outputLog;

    @Column(name = "error_log", columnDefinition = "TEXT")
    private String errorLog;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt = ZonedDateTime.now();

    public enum ExecutionStatus {
        PENDING, RUNNING, SUCCESS, FAILED, SKIPPED, CANCELLED
    }
}
