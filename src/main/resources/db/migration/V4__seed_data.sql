-- Seed data for development and demo purposes

-- Admin user (password: Admin@1234, BCrypt hash)
INSERT INTO users (id, username, email, password_hash, role, enabled)
VALUES ('00000000-0000-0000-0000-000000000001', 'admin', 'admin@devops.local',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', TRUE);

-- DevOps Engineer
INSERT INTO users (id, username, email, password_hash, role, enabled)
VALUES ('00000000-0000-0000-0000-000000000002', 'devops', 'devops@devops.local',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'DEVOPS_ENGINEER', TRUE);

-- Developer user
INSERT INTO users (id, username, email, password_hash, role, enabled)
VALUES ('00000000-0000-0000-0000-000000000003', 'developer', 'dev@devops.local',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'DEVELOPER', TRUE);

-- Viewer user
INSERT INTO users (id, username, email, password_hash, role, enabled)
VALUES ('00000000-0000-0000-0000-000000000004', 'viewer', 'viewer@devops.local',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'VIEWER', TRUE);

-- Sample repository
INSERT INTO repositories (id, name, url, provider, default_branch, created_by)
VALUES ('00000000-0000-0000-0000-000000000010', 'demo-api', 'https://github.com/demo/demo-api.git',
        'GITHUB', 'main', '00000000-0000-0000-0000-000000000001');

-- Sample pipeline
INSERT INTO pipelines (id, name, description, repository_id, pipeline_file, status, triggers, created_by)
VALUES ('00000000-0000-0000-0000-000000000020', 'CI Pipeline',
        'Build, test, and deploy demo-api',
        '00000000-0000-0000-0000-000000000010',
        '.devops/pipeline.yml', 'ACTIVE',
        '{"branches":["main","develop"],"events":["push","pull_request"]}',
        '00000000-0000-0000-0000-000000000001');

-- Build stages for the sample pipeline
INSERT INTO build_stages (id, pipeline_id, name, stage_order, type, commands, timeout_seconds)
VALUES ('00000000-0000-0000-0000-000000000030', '00000000-0000-0000-0000-000000000020',
        'Compile', 1, 'BUILD', '["mvn clean compile"]', 300);

INSERT INTO build_stages (id, pipeline_id, name, stage_order, type, commands, timeout_seconds)
VALUES ('00000000-0000-0000-0000-000000000031', '00000000-0000-0000-0000-000000000020',
        'Test', 2, 'TEST', '["mvn test"]', 600);

INSERT INTO build_stages (id, pipeline_id, name, stage_order, type, commands, timeout_seconds)
VALUES ('00000000-0000-0000-0000-000000000032', '00000000-0000-0000-0000-000000000020',
        'Package', 3, 'PACKAGE', '["mvn package -DskipTests"]', 300);

INSERT INTO build_stages (id, pipeline_id, name, stage_order, type, commands, timeout_seconds, retry_count)
VALUES ('00000000-0000-0000-0000-000000000033', '00000000-0000-0000-0000-000000000020',
        'Deploy', 4, 'DEPLOY', '["docker build -t demo-api .", "docker push demo-api:latest"]', 600, 2);
