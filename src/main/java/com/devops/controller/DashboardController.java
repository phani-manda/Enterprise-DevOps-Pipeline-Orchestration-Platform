package com.devops.controller;

import com.devops.dto.*;
import com.devops.service.CacheService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Aggregated metrics and platform statistics")
public class DashboardController {

    private final CacheService cacheService;

    @GetMapping("/metrics")
    @Operation(summary = "Get dashboard metrics (cached, refreshed every 5 min)")
    public ResponseEntity<ApiResponse<DashboardMetricsResponse>> getMetrics() {
        DashboardMetricsResponse metrics = cacheService.getDashboardMetrics();
        return ResponseEntity.ok(ApiResponse.success(metrics));
    }

    @PostMapping("/cache/invalidate")
    @Operation(summary = "Force refresh the metrics cache")
    public ResponseEntity<ApiResponse<Void>> invalidateCache() {
        cacheService.invalidateMetrics();
        return ResponseEntity.ok(ApiResponse.success("Cache invalidated, metrics will refresh on next request", null));
    }
}
