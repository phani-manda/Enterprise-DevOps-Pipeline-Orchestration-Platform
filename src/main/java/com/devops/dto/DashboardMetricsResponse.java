package com.devops.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardMetricsResponse {

    private long totalPipelines;
    private long activePipelines;
    private long totalBuilds;
    private long runningBuilds;
    private long failedBuildsToday;
    private double successRate;
    private long averageBuildDurationMs;
    private long totalUsers;
}
