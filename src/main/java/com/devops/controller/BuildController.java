package com.devops.controller;

import com.devops.dto.*;
import com.devops.security.SecurityUtils;
import com.devops.service.BuildService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/build")
@RequiredArgsConstructor
@Tag(name = "Builds", description = "Trigger, monitor, and manage build executions")
public class BuildController {

    private final BuildService buildService;

    @PostMapping("/trigger")
    @Operation(summary = "Trigger a new build for a pipeline")
    public ResponseEntity<ApiResponse<BuildResponse>> triggerBuild(
            @Valid @RequestBody BuildTriggerRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        BuildResponse response = buildService.triggerBuild(request, userId);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success("Build queued for execution", response));
    }

    @PostMapping("/{buildId}/cancel")
    @Operation(summary = "Cancel a running or queued build")
    public ResponseEntity<ApiResponse<BuildResponse>> cancelBuild(@PathVariable UUID buildId) {
        BuildResponse response = buildService.cancelBuild(buildId);
        return ResponseEntity.ok(ApiResponse.success("Build cancelled", response));
    }

    @GetMapping
    @Operation(summary = "List all builds with pagination")
    public ResponseEntity<ApiResponse<List<BuildResponse>>> getAllBuilds(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<BuildResponse> builds = buildService.getAllBuilds(pageable);
        return ResponseEntity.ok(ApiResponse.paginated(builds));
    }

    @GetMapping("/{buildId}")
    @Operation(summary = "Get build details by ID")
    public ResponseEntity<ApiResponse<BuildResponse>> getBuildById(@PathVariable UUID buildId) {
        BuildResponse response = buildService.getBuildById(buildId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/pipeline/{pipelineId}")
    @Operation(summary = "List builds for a specific pipeline")
    public ResponseEntity<ApiResponse<List<BuildResponse>>> getBuildsByPipeline(
            @PathVariable UUID pipelineId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<BuildResponse> builds = buildService.getBuildsByPipeline(pipelineId, pageable);
        return ResponseEntity.ok(ApiResponse.paginated(builds));
    }

    @GetMapping("/{buildId}/logs")
    @Operation(summary = "Get stage execution logs for a build")
    public ResponseEntity<ApiResponse<List<StageExecutionResponse>>> getBuildLogs(
            @PathVariable UUID buildId) {
        List<StageExecutionResponse> logs = buildService.getBuildLogs(buildId);
        return ResponseEntity.ok(ApiResponse.success(logs));
    }
}
