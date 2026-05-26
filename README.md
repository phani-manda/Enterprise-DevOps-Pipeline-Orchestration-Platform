# Enterprise DevOps Pipeline Orchestration Platform

> Enterprise-grade CI/CD orchestration backend — Spring Boot, Kafka, Redis, PostgreSQL.

[![CI](https://github.com/phani-manda/devops-pipeline-platform/actions/workflows/ci.yml/badge.svg)](https://github.com/phani-manda/devops-pipeline-platform/actions)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java 17](https://img.shields.io/badge/Java-17-orange.svg)](https://adoptium.net/)
[![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.2-green.svg)](https://spring.io/projects/spring-boot)

## Stack

| Layer       | Technology                        |
|-------------|-----------------------------------|
| Backend     | Java 17 · Spring Boot 3.2         |
| Security    | Spring Security 6 · JWT (access + refresh) |
| Database    | PostgreSQL 15 · Flyway migrations |
| Cache       | Redis 7                           |
| Messaging   | Apache Kafka 3                    |
| DevOps      | Docker · Docker Compose · GitHub Actions |
| Docs        | Swagger / OpenAPI 3               |
| Testing     | JUnit 5 · Mockito · TestContainers |

## Quick Start

```bash
git clone https://github.com/phani-manda/devops-pipeline-platform.git
cd devops-pipeline-platform
cp .env.example .env          # edit with your secrets
docker compose up -d          # postgres + redis + kafka + mailhog + app
```

Swagger UI → http://localhost:8080/swagger-ui.html

## Roles

| Role              | Permissions                                    |
|-------------------|------------------------------------------------|
| `ADMIN`           | Full access — user management, all CRUD        |
| `DEVOPS_ENGINEER` | Pipeline CRUD, build management, metrics       |
| `DEVELOPER`       | View pipelines, trigger builds, view logs      |
| `VIEWER`          | Read-only access to pipelines and builds       |

## Key APIs

```
POST /api/v1/auth/signup          Register new user
POST /api/v1/auth/login           Get JWT access + refresh tokens
POST /api/v1/auth/refresh-token   Refresh expired access token
POST /api/v1/auth/logout          Invalidate session

POST   /api/v1/pipelines           Create pipeline
GET    /api/v1/pipelines?page=0&size=10   List pipelines
GET    /api/v1/pipelines/{id}      Get pipeline details
PUT    /api/v1/pipelines/{id}      Update pipeline
DELETE /api/v1/pipelines/{id}      Delete pipeline

POST /api/v1/build/trigger         Trigger a new build
GET  /api/v1/build/{id}            Get build status
GET  /api/v1/build/{id}/logs       Get stage execution logs
POST /api/v1/build/{id}/cancel     Cancel running build

GET /api/v1/dashboard/metrics       Platform statistics
```

## Architecture

```
┌─────────────────────────────────────────────┐
│               REST API Layer                │
│     (Spring MVC Controllers + Swagger)      │
├────────────────┬────────────────────────────┤
│  Service Layer │   Security Layer (JWT)     │
│  (@Transactional) │ (RBAC: 4 roles)         │
├────────────────┼────────────────────────────┤
│   Kafka Queue  │   Redis Cache              │
│ (build-requests,│ (dashboard metrics,       │
│  build-results, │  session tokens)           │
│  notifications) │                           │
├────────────────┴────────────────────────────┤
│          PostgreSQL (JPA + Flyway)          │
│   users, repositories, pipelines, builds,  │
│   stage_executions, audit_logs, notifications│
└─────────────────────────────────────────────┘
```

## Database Schema

```
users ──< refresh_tokens
  │
  ├──< repositories ──< pipelines ──< build_stages
  │                         │
  ├──< builds ──────────────┘
  │      │
  │      ├──< stage_executions ──< build_stages
  │      └──< build_artifacts
  │
  ├──< audit_logs
  └──< notifications
```

## Running Tests

```bash
mvn verify -P test
```

## Deployment

Pushes to `main` trigger GitHub Actions:
1. Run tests against ephemeral Postgres container
2. Build + push Docker image to GHCR (with cache)
3. SSH deploy to VPS via `docker compose pull && up -d`

## Environment Variables

| Variable           | Description                  | Required |
|--------------------|------------------------------|----------|
| `DB_URL`           | PostgreSQL JDBC URL          | Yes      |
| `DB_USERNAME`      | Database user                | Yes      |
| `DB_PASSWORD`      | Database password            | Yes      |
| `JWT_SECRET`       | 256-bit base64 secret        | Yes      |
| `REDIS_HOST`       | Redis hostname               | Yes      |
| `KAFKA_BROKERS`    | Kafka bootstrap servers      | Yes      |
| `MAIL_HOST`        | SMTP host for alerts         | No       |
| `MAIL_PORT`        | SMTP port                    | No       |
| `MAIL_USERNAME`    | SMTP username                | No       |
| `MAIL_PASSWORD`    | SMTP password                | No       |

## Project Structure

```
src/
├── main/java/com/devops/
│   ├── DevOpsPipelineApplication.java
│   ├── config/           # Security, Redis, Kafka, OpenAPI config
│   ├── security/         # JWT service, filter, principal, utils
│   ├── entity/           # JPA entities (10 entities)
│   ├── dto/              # Request/response DTOs with validation
│   ├── repository/       # Spring Data JPA repositories
│   ├── service/          # Business logic (auth, pipeline, build, cache, notification)
│   ├── controller/       # REST controllers (auth, pipeline, build, dashboard)
│   ├── kafka/            # Producers, consumers, DTOs
│   ├── exception/        # Custom exceptions + global handler
│   └── cache/            # Redis caching service
├── main/resources/
│   ├── application.yml
│   ├── application-prod.yml
│   └── db/migration/     # Flyway SQL migrations
└── test/
```

## License

MIT
