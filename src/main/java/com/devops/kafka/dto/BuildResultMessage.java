package com.devops.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuildResultMessage {

    private UUID buildId;
    private UUID pipelineId;
    private String status;
    private String stageName;
    private Integer exitCode;
    private String outputLog;
    private String errorLog;
    private long durationMs;
    private Integer attempt;
}
