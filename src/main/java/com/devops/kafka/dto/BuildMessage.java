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
public class BuildMessage {

    private UUID buildId;
    private UUID pipelineId;
    private String pipelineName;
    private String branch;
    private String commitSha;
    private UUID triggeredBy;
    private String triggerType;
    private long timestamp;
}
