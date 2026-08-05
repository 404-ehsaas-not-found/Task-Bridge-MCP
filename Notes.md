## Day 1
- Docker Compose + Postgres config added
- Spring Boot connects to Postgres port, but getting:
  FATAL: password authentication failed for user "taskbridge"
- Tried `docker compose down -v` + recreate — still failing
- Next: check docker exec into container and verify pg_hba/user directly

## Day 1 (resolved)
- Root cause 1: a native PostgreSQL Windows service (postgresql-x64-16) was already
  running and bound to port 5432, intercepting connections meant for the Docker
  container — caused "password authentication failed" even though the Docker
  container's credentials were correct all along.
  Fix: stopped the native service via Windows Services, set it to Manual startup
  so it won't auto-start again.
- Root cause 2: after fixing the port conflict, hit a second error —
  FATAL: invalid value for parameter "TimeZone": "Asia/Calcutta"
  Java/Windows reports the timezone using an old name Postgres doesn't recognize.
  Tried fixing via .mvn/jvm.config — didn't work (spring-boot:run forks a separate
  JVM that doesn't inherit it). Tried fixing via the JDBC URL's `options` param —
  didn't work either (driver sends the timezone during initial handshake, before
  `options` is applied).
  Actual fix: added TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata")) as the
  first line of main(), before SpringApplication.run() — forces it at JVM level
  regardless of how the app is launched.
- App now starts cleanly and connects to Postgres successfully.

## Day 2 — Schema, entities, repositories, DTOs
- Designed the projects/tasks schema on paper first
- Created db/migration/V1__init_schema.sql — Flyway applied it successfully,
  both tables created with FK (tasks.project_id -> projects.id) and CHECK
  constraints on status/priority
- Verified table creation directly via `docker exec ... psql -c "\dt"`
- Added Project and Task JPA entities — startup with ddl-auto=validate passed,
  confirming the entity mappings exactly match the real schema
- Added ProjectRepository and TaskRepository (Spring Data JPA) with derived
  query methods: findByProjectId, findByProjectIdAndStatus — confirmed via
  "Found 2 JPA repository interfaces" in the startup log
- Added ProjectDto/TaskDto (flattened — TaskDto holds projectId as a Long,
  not a nested Project object, to avoid entity graph leakage) and
  CreateProjectRequest/CreateTaskRequest with Bean Validation annotations
  (@NotBlank, @NotNull) — validation will activate once wired into controllers
- Next: service layer (TaskService, ProjectService) — business logic and
  entity <-> DTO mapping

## Day 3 — Service layer, controllers, manual testing
- Added ProjectService and TaskService (constructor injection, entity<->DTO mapping)
- Added ProjectController and TaskController (thin, delegate-only)
- Manually tested all endpoints in Postman:
  - Create/list projects — working
  - Create task (status defaults to TODO via @PrePersist) — working
  - List tasks by project, filter by status — working
  - Update task status (updatedAt refreshes via @PreUpdate) — working
  - Validation: missing required field -> 400 — working
  - Invalid projectId on task creation -> 500 (raw stack trace, to be
    cleaned up with a global exception handler in Phase 5) — expected for now
- Full CRUD chain (controller -> service -> repository -> Postgres) verified end-to-end

## Day 3 (continued) — Unit tests, Phase 1 complete
- Added ProjectServiceTest and TaskServiceTest using JUnit 5 + Mockito
- Mocked repositories to test service logic in isolation, no real DB involved
- Covered: successful creation, not-found exceptions, status filtering branching,
  and verified save() is never called when validation fails (createTask with
  a nonexistent projectId)
- All tests passing (exit code 0)

### Phase 1 complete
- Full CRUD over REST for projects and tasks
- Postgres persistence via Flyway-managed schema
- Manually verified via Postman (8 scenarios, all passing)
- Automated unit test coverage for service layer logic
- Next: Phase 2 — GitHub API integration