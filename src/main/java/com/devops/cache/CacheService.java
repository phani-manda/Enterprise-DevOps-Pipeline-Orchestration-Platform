package com.devops.service;

import com.devops.dto.DashboardMetricsResponse;
import com.devops.repository.BuildRepository;
import com.devops.repository.PipelineRepository;
import com.devops.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final PipelineRepository pipelineRepository;
    private final BuildRepository buildRepository;
    private final UserRepository userRepository;

    private static final String METRICS_KEY = "dashboard:metrics";
    private static final String ACTIVE_BUILDS_KEY = "builds:active";
    private static final Duration METRICS_TTL = Duration.ofMinutes(5);
    private static final Duration ACTIVE_BUILDS_TTL = Duration.ofSeconds(30);

    public DashboardMetricsResponse getDashboardMetrics() {
        Object cached = redisTemplate.opsForValue().get(METRICS_KEY);
        if (cached != null) {
            try {
                return objectMapper.readValue(cached.toString(), DashboardMetricsResponse.class);
            } catch (JsonProcessingException e) {
                log.warn("Failed to deserialize cached metrics, recomputing");
            }
        }
        return computeAndCacheMetrics();
    }

    public void cacheActivePipelineCount(long count) {
        redisTemplate.opsForValue().set("pipelines:active:count", count, Duration.ofMinutes(1));
    }

    public void invalidateMetrics() {
        redisTemplate.delete(METRICS_KEY);
    }

    public void cacheUserSession(UUID userId, String tokenHash) {
        redisTemplate.opsForValue().set(
                "session:" + userId, tokenHash, Duration.ofHours(24));
    }

    public boolean isSessionValid(UUID userId, String tokenHash) {
        Object stored = redisTemplate.opsForValue().get("session:" + userId);
        return stored != null && stored.toString().equals(tokenHash);
    }

    public void invalidateSession(UUID userId) {
        redisTemplate.delete("session:" + userId);
    }

    @Scheduled(fixedRate = 300000)
    protected void refreshMetrics() {
        log.debug("Refreshing dashboard metrics cache");
        computeAndCacheMetrics();
    }

    private DashboardMetricsResponse computeAndCacheMetrics() {
        long totalPipelines = pipelineRepository.count();
        long activePipelines = pipelineRepository.countByStatus(
                com.devops.entity.Pipeline.PipelineStatus.ACTIVE);
        long totalBuilds = buildRepository.count();
        long runningBuilds = buildRepository.countByStatus(
                com.devops.entity.Build.BuildStatus.RUNNING);
        long failedBuildsToday = buildRepository.countFailedBuildsToday();
        long totalUsers = userRepository.countByEnabledTrue();
        long avgDuration = buildRepository.averageBuildDuration();

        long completedBuilds = totalBuilds - runningBuilds;
        double successRate = totalBuilds > 0
                ? (double) buildRepository.countByStatus(com.devops.entity.Build.BuildStatus.SUCCESS)
                / Math.max(1, completedBuilds) * 100.0
                : 0.0;

        DashboardMetricsResponse metrics = DashboardMetricsResponse.builder()
                .totalPipelines(totalPipelines)
                .activePipelines(activePipelines)
                .totalBuilds(totalBuilds)
                .runningBuilds(runningBuilds)
                .failedBuildsToday(failedBuildsToday)
                .successRate(Math.round(successRate * 100.0) / 100.0)
                .averageBuildDurationMs(avgDuration)
                .totalUsers(totalUsers)
                .build();

        try {
            redisTemplate.opsForValue().set(METRICS_KEY, objectMapper.writeValueAsString(metrics),
                    METRICS_TTL.getSeconds(), TimeUnit.SECONDS);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize metrics for caching", e);
        }

        return metrics;
    }
}
