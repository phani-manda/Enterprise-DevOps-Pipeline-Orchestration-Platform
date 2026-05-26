package com.devops.kafka;

import com.devops.entity.Build;
import com.devops.entity.StageExecution;
import com.devops.kafka.dto.BuildMessage;
import com.devops.kafka.dto.BuildResultMessage;
import com.devops.repository.BuildRepository;
import com.devops.repository.PipelineRepository;
import com.devops.repository.StageExecutionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BuildResultConsumer {

    private final BuildRepository buildRepository;
    private final StageExecutionRepository stageExecutionRepository;
    private final PipelineRepository pipelineRepository;

    @KafkaListener(topics = "build-results", groupId = "${spring.application.name}-build-group")
    @Transactional
    public void consumeBuildResult(BuildResultMessage result) {
        log.info("Received build result: buildId={}, status={}", result.getBuildId(), result.getStatus());

        var build = buildRepository.findById(result.getBuildId())
                .orElse(null);
        if (build == null) {
            log.warn("Build not found: {}", result.getBuildId());
            return;
        }

        Build.BuildStatus newStatus = Build.BuildStatus.valueOf(result.getStatus());
        build.setStatus(newStatus);

        if ("RUNNING".equals(result.getStatus())) {
            build.setStartedAt(ZonedDateTime.now());
        }

        if ("SUCCESS".equals(result.getStatus()) || "FAILED".equals(result.getStatus()) 
                || "CANCELLED".equals(result.getStatus())) {
            build.setFinishedAt(ZonedDateTime.now());
            if (build.getStartedAt() != null) {
                build.setDurationMs(
                        java.time.Duration.between(build.getStartedAt(), build.getFinishedAt()).toMillis());
            }
        }

        buildRepository.save(build);

        if ("SUCCESS".equals(result.getStatus()) || "FAILED".equals(result.getStatus())) {
            var pipelineOpt = pipelineRepository.findById(build.getPipeline().getId());
            pipelineOpt.ifPresent(pipeline -> {
                pipeline.setLastRunAt(ZonedDateTime.now());
                pipelineRepository.save(pipeline);
            });
        }

        log.info("Build {} updated to status {}", result.getBuildId(), result.getStatus());
    }
}
