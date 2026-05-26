package com.devops.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuildTriggerRequest {

    @NotNull(message = "Pipeline ID is required")
    private UUID pipelineId;

    @NotBlank(message = "Branch is required")
    private String branch;

    private String commitSha;
    private String commitMessage;
}
