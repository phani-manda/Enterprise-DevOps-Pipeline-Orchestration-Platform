package com.devops.service;

import com.devops.dto.*;
import com.devops.entity.*;
import com.devops.exception.*;
import com.devops.kafka.KafkaProducer;
import com.devops.kafka.dto.BuildMessage;
import com.devops.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BuildService {

    private final BuildRepository buildRepository;
    private final StageExecutionRepository stageExecutionRepository;
    private final PipelineRepository pipelineRepository;
    private final UserRepository userRepository;
    private final KafkaProducer kafkaProducer;

    @Transactional
    public BuildResponse triggerBuild(BuildTriggerRequest request, UUID userId) {
        Pipeline pipeline = pipelineRepository.findById(request.getPipelineId())
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline", request.getPipelineId()));

        if (pipeline.getStatus() != Pipeline.PipelineStatus.ACTIVE) {
            throw new BadRequestException("Pipeline is not active. Current status: " + pipeline.getStatus());
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Build build = Build.builder()
                .pipeline(pipeline)
                .status(Build.BuildStatus.QUEUED)
                .branch(request.getBranch())
                .commitSha(request.getCommitSha())
                .commitMessage(request.getCommitMessage())
                .triggeredBy(user)
                .triggerType(Build.TriggerType.MANUAL)
                .build();

        build = buildRepository.save(build);
        log.info("Build triggered: {} for pipeline {}", build.getId(), pipeline.getName());

        BuildMessage message = BuildMessage.builder()
                .buildId(build.getId())
                .pipelineId(pipeline.getId())
                .pipelineName(pipeline.getName())
                .branch(request.getBranch())
                .commitSha(request.getCommitSha())
                .triggeredBy(userId)
                .triggerType("MANUAL")
                .timestamp(System.currentTimeMillis())
                .build();

        kafkaProducer.sendBuildRequest(message);

        return mapToResponse(build);
    }

    @Transactional
    public BuildResponse cancelBuild(UUID buildId) {
        Build build = buildRepository.findById(buildId)
                .orElseThrow(() -> new ResourceNotFoundException("Build", buildId));

        if (build.getStatus() == Build.BuildStatus.SUCCESS
                || build.getStatus() == Build.BuildStatus.FAILED
                || build.getStatus() == Build.BuildStatus.CANCELLED) {
            throw new BadRequestException("Cannot cancel build in terminal state: " + build.getStatus());
        }

        build.setStatus(Build.BuildStatus.CANCELLED);
        build.setFinishedAt(ZonedDateTime.now());
        if (build.getStartedAt() != null) {
            build.setDurationMs(
                    java.time.Duration.between(build.getStartedAt(), build.getFinishedAt()).toMillis());
        }
        build = buildRepository.save(build);
        log.info("Build cancelled: {}", buildId);

        return mapToResponse(build);
    }

    @Transactional(readOnly = true)
    public BuildResponse getBuildById(UUID buildId) {
        Build build = buildRepository.findByIdWithPipeline(buildId)
                .orElseThrow(() -> new ResourceNotFoundException("Build", buildId));
        return mapToResponse(build);
    }

    @Transactional(readOnly = true)
    public Page<BuildResponse> getAllBuilds(Pageable pageable) {
        return buildRepository.findAllWithPipeline(pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<BuildResponse> getBuildsByPipeline(UUID pipelineId, Pageable pageable) {
        return buildRepository.findByPipelineId(pipelineId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public List<StageExecutionResponse> getBuildLogs(UUID buildId) {
        List<StageExecution> executions = stageExecutionRepository
                .findByBuildIdOrderByStageStageOrderAsc(buildId);

        return executions.stream()
                .map(e -> StageExecutionResponse.builder()
                        .id(e.getId())
                        .buildId(e.getBuild().getId())
                        .stageId(e.getStage().getId())
                        .stageName(e.getStage().getName())
                        .status(e.getStatus().name())
                        .startedAt(e.getStartedAt())
                        .finishedAt(e.getFinishedAt())
                        .durationMs(e.getDurationMs())
                        .attempt(e.getAttempt())
                        .exitCode(e.getExitCode())
                        .outputLog(e.getOutputLog())
                        .errorLog(e.getErrorLog())
                        .build())
                .toList();
    }

    private BuildResponse mapToResponse(Build build) {
        Pipeline pipeline = build.getPipeline();
        return BuildResponse.builder()
                .id(build.getId())
                .pipelineId(pipeline.getId())
                .pipelineName(pipeline.getName())
                .status(build.getStatus().name())
                .branch(build.getBranch())
                .commitSha(build.getCommitSha())
                .commitMessage(build.getCommitMessage())
                .triggeredBy(build.getTriggeredBy() != null ? build.getTriggeredBy().getUsername() : null)
                .triggerType(build.getTriggerType().name())
                .startedAt(build.getStartedAt())
                .finishedAt(build.getFinishedAt())
                .durationMs(build.getDurationMs())
                .createdAt(build.getCreatedAt())
                .build();
    }
}
