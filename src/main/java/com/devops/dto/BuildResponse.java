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
public class BuildResponse {

    private UUID id;
    private UUID pipelineId;
    private String pipelineName;
    private String status;
    private String branch;
    private String commitSha;
    private String commitMessage;
    private String triggeredBy;
    private String triggerType;
    private ZonedDateTime startedAt;
    private ZonedDateTime finishedAt;
    private Long durationMs;
    private ZonedDateTime createdAt;
}
