package com.devops.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.ZonedDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageExecutionResponse {

    private UUID id;
    private UUID buildId;
    private UUID stageId;
    private String stageName;
    private String status;
    private ZonedDateTime startedAt;
    private ZonedDateTime finishedAt;
    private Long durationMs;
    private Integer attempt;
    private Integer exitCode;
    private String outputLog;
    private String errorLog;
}
