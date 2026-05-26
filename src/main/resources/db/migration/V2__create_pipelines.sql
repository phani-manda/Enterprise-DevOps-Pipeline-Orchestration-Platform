CREATE TABLE repositories (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL,
    url VARCHAR(500) NOT NULL UNIQUE,
    provider VARCHAR(20) NOT NULL DEFAULT 'GITHUB',
    default_branch VARCHAR(100) NOT NULL DEFAULT 'main',
    -- Using text[] array type in H2 requires special handling, let's use a simpler approach
    webhook_secret VARCHAR(255),
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE pipelines (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    repository_id UUID NOT NULL REFERENCES repositories(id) ON DELETE CASCADE,
    pipeline_file VARCHAR(100) NOT NULL DEFAULT '.devops/pipeline.yml',
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    triggers JSONB NOT NULL DEFAULT '{"branches":["main"],"events":["push"]}',
    environment_vars JSONB DEFAULT '{}',
    created_by UUID NOT NULL REFERENCES users(id),
    last_run_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE build_stages (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    pipeline_id UUID NOT NULL REFERENCES pipelines(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    stage_order INTEGER NOT NULL,
    type VARCHAR(20) NOT NULL DEFAULT 'BUILD',
    commands JSONB NOT NULL DEFAULT '[]',
    timeout_seconds INTEGER NOT NULL DEFAULT 600,
    retry_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_repositories_created_by ON repositories(created_by);
CREATE INDEX idx_pipelines_repo ON pipelines(repository_id);
CREATE INDEX idx_pipelines_status ON pipelines(status);
CREATE INDEX idx_pipelines_created_by ON pipelines(created_by);
CREATE INDEX idx_build_stages_pipeline ON build_stages(pipeline_id);
