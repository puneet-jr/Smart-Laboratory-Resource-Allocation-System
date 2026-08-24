# Smart Laboratory Resource Allocation: Project Plan

## Purpose and Research Contribution

This project is a research-backed academic laboratory allocation prototype, not a CRUD-only booking system. It evaluates **DFW-GPR: Dynamic Fairness-Weighted allocation with Grace-Period Reclamation** against FCFS and static-priority baselines.

DFW-GPR addresses four measurable problems: FCFS ignores fairness and resource fit; concurrent requests can create double bookings; no-show bookings waste scarce capacity; and local-lab-only allocation wastes compatible capacity in sibling labs. Its contribution is the evaluated combination of fairness-weighted interval allocation, automatic no-show reclamation, and RMI-based spillover. It must be presented as a prototype contribution evaluated in this setting, not as a claim that no related work exists.

## Module and Package Ownership

| Module | Packages and responsibility |
| --- | --- |
| `smartlab-core` | `domain` allocation inputs/decisions; `algorithm` DFW-GPR, FCFS, static priority, weighted interval scheduling; `metrics` fairness/utilization metrics; `simulation` seeded workloads and experiment results |
| `smartlab-api` | `security` users, JWT, refresh-token rotation, RBAC; `catalog` departments, labs, resources, certifications, maintenance and compatible-resource search; `booking` concurrency-safe lifecycle; `allocation`, `audit`, `waitlist`, `notification`, and reporting endpoints |
| `smartlab-federation` | RMI contracts, lab nodes, local-first spillover client, and failure fallback |
| `smartlab-legacy-web` | Servlet/JDBC walk-in registration, JSP portal, and WildFly EJB demonstration |
| `smartlab-desktop` | JavaFX/FXML technician occupancy, check-in/out, maintenance, and override console |

The Spring API is the only operational booking writer. JavaFX and legacy clients call its APIs or remain isolated demonstration modules; they do not bypass booking rules through direct database writes.

## Delivery Phases

1. **Foundation (complete):** Maven multi-module setup, Docker PostgreSQL, Flyway, Spring API, booking overlap constraint, algorithm baselines, RMI/JavaFX/legacy scaffolds.
2. **Core domain and security (complete):** departments, labs, resources, certifications, maintenance windows, compatible-resource search, refresh-token rotation, RBAC, and booking ownership enforcement.
3. **Concurrency and allocation (complete):** audit events, request batching, configurable DFW-GPR score, deterministic workload runner, and baselines.
4. **Reclamation and federation (complete prototype):** persistent waitlist, expiry re-offering, notifications, two virtual RMI nodes, timeout/local-only fallback.
5. **Syllabus clients (complete code artifacts):** JavaFX technician flows and a Servlet/JSP/EJB WAR for WildFly deployment.
6. **Evaluation and paper (complete reproducibility artifacts):** JMeter 200-client test plan, deterministic seeded workloads, Docker deployment definition, and persisted figure inputs. The paper itself remains an authoring deliverable.

## Paper Evaluation Plan

Use identical fixed-seed workloads for FCFS, static priority, and DFW-GPR. Include normal demand, oversubscription, no-show-heavy, and cross-department workloads. Persist decision inputs, strategy name, score breakdown, output, and seed so a result can be replayed.

Report utilization, Jain's fairness index, average/p95 wait time, allocation latency, accepted/rejected/conflict rate, reclaimed no-show capacity, federation acceptance rate, and active double-booking count. Acceptance targets are zero active double bookings under 200 concurrent attempts and measurable DFW-GPR utilization/fairness improvement under constrained workloads.

## Syllabus Mapping

| Area | Demonstration |
| --- | --- |
| Multithreading | `ExecutorService`, `ReentrantLock`, optimistic locking, race-condition benchmark |
| JavaFX | FXML technician console |
| RMI | sibling-lab spillover with failure fallback |
| Servlets/JDBC | walk-in registration and raw JDBC reporting |
| JSP/EJB | JSP portal and WildFly stateless EJB facade |
| Spring | REST, validation, scheduling, security, externalized configuration |
| Hibernate | JPA relationships, Criteria API compatibility search, `@Version` |

## Quality Gates

- Unit tests cover scoring, interval selection, certifications, maintenance, token rotation, and ownership rules.
- PostgreSQL-backed tests cover migrations and interval exclusion constraints; H2 is not an acceptable substitute for those tests.
- Docker Compose starts API and PostgreSQL; `/actuator/health` is healthy after Flyway migration.
- JMeter test asserts one active booking for one contested resource/time range, with zero overlaps.

## Assumptions

The project uses Java 22, Spring Boot 3.4.x, PostgreSQL 16, Maven Wrapper, Docker Compose, JavaFX, Java RMI, and JMeter. Check-in is simulated in the first version; RFID/QR integration is a future extension.

## Foundation Status: Complete

The Spring API foundation now uses `domain`, `repository`, `security`, and `api` packages. It contains the seven required JPA entities, Flyway migrations, deterministic seed data, BCrypt/JWT registration and login, OpenAPI Swagger UI, admin-only Lab and ResourceItem writes, and pending-only BookingRequest creation. `mvn test` verifies the repository, JWT service, Swagger access, role enforcement, and pending booking status.

The implementation now includes concurrency-safe booking, allocation orchestration, reproducible experiments, recovery, federation and syllabus clients. See `docs/PROJECT_IMPLEMENTATION_GUIDE.md` for final operational paths.

## Concurrency-Safe Booking Status: Complete

Pending requests pass through an admin-only confirmation pipeline. A fair `ReentrantLock` serializes local requests per resource, and the lock encloses the entire transaction commit. The API then queries and locks active overlaps; PostgreSQL's partial `EXCLUDE USING gist` constraint independently rejects overlapping confirmed or checked-in intervals across multiple API instances. A successful confirmation writes an immutable decision-audit record and is reused by batch allocation and waitlist acceptance.
