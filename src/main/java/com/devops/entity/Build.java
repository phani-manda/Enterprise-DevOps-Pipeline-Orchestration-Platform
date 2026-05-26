package com.devops.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "builds")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Build {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pipeline_id", nullable = false)
    private Pipeline pipeline;

    @Builder.Default
    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private BuildStatus status = BuildStatus.QUEUED;

    @Column(nullable = false, length = 100)
    private String branch;

    @Column(name = "commit_sha", length = 40)
    private String commitSha;

    @Column(name = "commit_message", columnDefinition = "TEXT")
    private String commitMessage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "triggered_by")
    private User triggeredBy;

    @Builder.Default
    @Column(name = "trigger_type", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private TriggerType triggerType = TriggerType.MANUAL;

    @Column(name = "started_at")
    private ZonedDateTime startedAt;

    @Column(name = "finished_at")
    private ZonedDateTime finishedAt;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt = ZonedDateTime.now();

    public enum BuildStatus {
        QUEUED, RUNNING, SUCCESS, FAILED, CANCELLED
    }

    public enum TriggerType {
        MANUAL, WEBHOOK, SCHEDULED, API
    }
}
