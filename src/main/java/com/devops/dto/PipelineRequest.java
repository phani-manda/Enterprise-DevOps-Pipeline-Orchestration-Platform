package com.devops.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PipelineRequest {

    @NotBlank(message = "Pipeline name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @NotNull(message = "Repository ID is required")
    private UUID repositoryId;

    @Builder.Default
    private String pipelineFile = ".devops/pipeline.yml";

    private String triggers;
    private String environmentVars;

    @Builder.Default
    private List<StageRequest> stages = new ArrayList<>();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StageRequest {
        @NotBlank
        private String name;
        @NotNull
        private Integer stageOrder;
        private String type;
        private String commands;
        private Integer timeoutSeconds;
        private Integer retryCount;
    }
}
