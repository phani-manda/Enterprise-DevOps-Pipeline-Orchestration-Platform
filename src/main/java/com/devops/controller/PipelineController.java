package com.devops.controller;

import com.devops.dto.*;
import com.devops.entity.Pipeline;
import com.devops.security.SecurityUtils;
import com.devops.service.PipelineService;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pipelines")
@RequiredArgsConstructor
@Tag(name = "Pipelines", description = "CRUD operations for CI/CD pipelines")
public class PipelineController {

    private final PipelineService pipelineService;

    @PostMapping
    @Operation(summary = "Create a new pipeline")
    public ResponseEntity<ApiResponse<PipelineResponse>> createPipeline(
            @Valid @RequestBody PipelineRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        PipelineResponse response = pipelineService.createPipeline(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Pipeline created", response));
    }

    @GetMapping
    @Operation(summary = "List all pipelines with pagination")
    public ResponseEntity<ApiResponse<List<PipelineResponse>>> getAllPipelines(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<PipelineResponse> pipelines = pipelineService.getAllPipelines(pageable);
        return ResponseEntity.ok(ApiResponse.paginated(pipelines));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get pipeline by ID")
    public ResponseEntity<ApiResponse<PipelineResponse>> getPipelineById(@PathVariable UUID id) {
        PipelineResponse response = pipelineService.getPipelineById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/repository/{repositoryId}")
    @Operation(summary = "List pipelines by repository")
    public ResponseEntity<ApiResponse<List<PipelineResponse>>> getPipelinesByRepository(
            @PathVariable UUID repositoryId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<PipelineResponse> pipelines = pipelineService.getPipelinesByRepository(repositoryId, pageable);
        return ResponseEntity.ok(ApiResponse.paginated(pipelines));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a pipeline")
    public ResponseEntity<ApiResponse<PipelineResponse>> updatePipeline(
            @PathVariable UUID id,
            @Valid @RequestBody PipelineRequest request) {
        PipelineResponse response = pipelineService.updatePipeline(id, request);
        return ResponseEntity.ok(ApiResponse.success("Pipeline updated", response));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVOPS_ENGINEER')")
    @Operation(summary = "Update pipeline status")
    public ResponseEntity<ApiResponse<Void>> updatePipelineStatus(
            @PathVariable UUID id,
            @RequestBody Map<String, String> statusRequest) {
        Pipeline.PipelineStatus status = Pipeline.PipelineStatus.valueOf(
                statusRequest.get("status").toUpperCase());
        pipelineService.updatePipelineStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Pipeline status updated", null));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVOPS_ENGINEER')")
    @Operation(summary = "Delete a pipeline")
    public ResponseEntity<ApiResponse<Void>> deletePipeline(@PathVariable UUID id) {
        pipelineService.deletePipeline(id);
        return ResponseEntity.ok(ApiResponse.success("Pipeline deleted", null));
    }
}
