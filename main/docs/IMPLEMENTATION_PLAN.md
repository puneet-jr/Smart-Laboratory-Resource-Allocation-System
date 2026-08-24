# Implementation Plan

## Phase 0: Foundation - complete in this commit

- [x] Confirm Java, Docker, Git, and Maven Wrapper setup.
- [x] Establish the Maven module boundaries and architecture documentation.
- [x] Implement deterministic allocation strategies and booking overlap protection foundation.
- [x] Add PostgreSQL/Docker/Flyway configuration.

## Phase 1: Core domain and security - complete

1. [x] Add department, lab, resource, certification, maintenance-window, and refresh-token entities.
2. [x] Add BCrypt login, rotating refresh tokens, logout revocation, and role-restricted endpoints.
3. [x] Add catalog creation APIs and compatible-resource search with Hibernate Criteria API.
4. [x] Enforce booking ownership plus certification, active-resource, and maintenance-window checks.

## Phase 2: Allocation experiments - complete

1. [x] Add a deterministic synthetic workload generator with a fixed random seed.
2. [x] Persist policy weights, chosen strategy, workload specification, and result in `allocation_runs`.
3. [x] Report utilization, average wait, allocation latency, acceptance/rejection rate, and Jain's fairness index for all three strategies.

## Phase 3: Federation and recovery - complete prototype implementation

1. [x] Start two virtual RMI lab nodes and implement sibling spillover.
2. [x] Add timeout/circuit-breaker behavior and a local-only fallback.
3. [x] Re-offer grace-period expirations to a persistent waitlist and persist notifications.

## Phase 4: Syllabus clients and final validation - complete artifacts

1. [x] Complete JavaFX occupancy, check-in/out, maintenance, and return-to-service views.
2. [x] Package the legacy WAR for WildFly with Servlet/JSP/EJB and read-only JDBC reporting.
3. [x] Commit a parameterized 200-client JMeter scenario and execution guide.
4. [x] Produce reproducible figure inputs through persisted fixed-seed experiment runs.
