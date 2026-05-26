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
public class PipelineResponse {

    private UUID id;
    private String name;
    private String description;
    private UUID repositoryId;
    private String repositoryName;
    private String pipelineFile;
    private String status;
    private String triggers;
    private String environmentVars;
    private UUID createdBy;
    private String createdByUsername;
    private ZonedDateTime lastRunAt;
    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;
}
