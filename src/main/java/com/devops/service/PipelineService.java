package com.devops.service;

import com.devops.dto.PipelineRequest;
import com.devops.dto.PipelineResponse;
import com.devops.entity.*;
import com.devops.exception.*;
import com.devops.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PipelineService {

    private final PipelineRepository pipelineRepository;
    private final BuildStageRepository buildStageRepository;
    private final RepositoryRepository repositoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public PipelineResponse createPipeline(PipelineRequest request, UUID userId) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        var repo = repositoryRepository.findById(request.getRepositoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Repository", request.getRepositoryId()));

        Pipeline pipeline = Pipeline.builder()
                .name(request.getName())
                .description(request.getDescription())
                .repository(repo)
                .pipelineFile(request.getPipelineFile())
                .triggers(request.getTriggers() != null ? request.getTriggers()
                        : "{\"branches\":[\"main\"],\"events\":[\"push\"]}")
                .environmentVars(request.getEnvironmentVars() != null ? request.getEnvironmentVars() : "{}")
                .status(Pipeline.PipelineStatus.DRAFT)
                .createdBy(user)
                .build();

        pipeline = pipelineRepository.save(pipeline);

        if (request.getStages() != null && !request.getStages().isEmpty()) {
            List<BuildStage> stages = request.getStages().stream()
                    .map(s -> BuildStage.builder()
                            .pipeline(pipeline)
                            .name(s.getName())
                            .stageOrder(s.getStageOrder())
                            .type(s.getType() != null ? BuildStage.StageType.valueOf(s.getType()) : BuildStage.StageType.BUILD)
                            .commands(s.getCommands() != null ? s.getCommands() : "[]")
                            .timeoutSeconds(s.getTimeoutSeconds() != null ? s.getTimeoutSeconds() : 600)
                            .retryCount(s.getRetryCount() != null ? s.getRetryCount() : 0)
                            .build())
                    .collect(Collectors.toList());
            buildStageRepository.saveAll(stages);
        }

        log.info("Pipeline created: {} by user {}", pipeline.getName(), user.getUsername());
        return mapToResponse(pipeline);
    }

    @Transactional(readOnly = true)
    public Page<PipelineResponse> getAllPipelines(Pageable pageable) {
        return pipelineRepository.findAllWithDetails(pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public PipelineResponse getPipelineById(UUID id) {
        Pipeline pipeline = pipelineRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline", id));
        return mapToResponse(pipeline);
    }

    @Transactional(readOnly = true)
    public Page<PipelineResponse> getPipelinesByRepository(UUID repositoryId, Pageable pageable) {
        return pipelineRepository.findByRepositoryId(repositoryId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public PipelineResponse updatePipeline(UUID id, PipelineRequest request) {
        Pipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline", id));

        if (request.getName() != null) {
            pipeline.setName(request.getName());
        }
        if (request.getDescription() != null) {
            pipeline.setDescription(request.getDescription());
        }
        if (request.getPipelineFile() != null) {
            pipeline.setPipelineFile(request.getPipelineFile());
        }
        if (request.getTriggers() != null) {
            pipeline.setTriggers(request.getTriggers());
        }
        if (request.getEnvironmentVars() != null) {
            pipeline.setEnvironmentVars(request.getEnvironmentVars());
        }

        if (request.getStages() != null && !request.getStages().isEmpty()) {
            buildStageRepository.deleteByPipelineId(pipeline.getId());
            List<BuildStage> stages = request.getStages().stream()
                    .map(s -> BuildStage.builder()
                            .pipeline(pipeline)
                            .name(s.getName())
                            .stageOrder(s.getStageOrder())
                            .type(s.getType() != null ? BuildStage.StageType.valueOf(s.getType()) : BuildStage.StageType.BUILD)
                            .commands(s.getCommands() != null ? s.getCommands() : "[]")
                            .timeoutSeconds(s.getTimeoutSeconds() != null ? s.getTimeoutSeconds() : 600)
                            .retryCount(s.getRetryCount() != null ? s.getRetryCount() : 0)
                            .build())
                    .collect(Collectors.toList());
            buildStageRepository.saveAll(stages);
        }

        pipeline = pipelineRepository.save(pipeline);
        log.info("Pipeline updated: {}", pipeline.getName());
        return mapToResponse(pipeline);
    }

    @Transactional
    public void updatePipelineStatus(UUID id, Pipeline.PipelineStatus status) {
        Pipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline", id));
        pipeline.setStatus(status);
        pipelineRepository.save(pipeline);
        log.info("Pipeline {} status changed to {}", pipeline.getName(), status);
    }

    @Transactional
    public void deletePipeline(UUID id) {
        Pipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline", id));
        pipelineRepository.delete(pipeline);
        log.info("Pipeline deleted: {}", pipeline.getName());
    }

    private PipelineResponse mapToResponse(Pipeline pipeline) {
        return PipelineResponse.builder()
                .id(pipeline.getId())
                .name(pipeline.getName())
                .description(pipeline.getDescription())
                .repositoryId(pipeline.getRepository().getId())
                .repositoryName(pipeline.getRepository().getName())
                .pipelineFile(pipeline.getPipelineFile())
                .status(pipeline.getStatus().name())
                .triggers(pipeline.getTriggers())
                .environmentVars(pipeline.getEnvironmentVars())
                .createdBy(pipeline.getCreatedBy().getId())
                .createdByUsername(pipeline.getCreatedBy().getUsername())
                .lastRunAt(pipeline.getLastRunAt())
                .createdAt(pipeline.getCreatedAt())
                .updatedAt(pipeline.getUpdatedAt())
                .build();
    }
}
