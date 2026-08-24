# Smart Laboratory Resource Allocation - Presentation Notes

## 1. Project Title

**Smart Laboratory Resource Allocation using DFW-GPR**

DFW-GPR means **Dynamic Fairness-Weighted allocation with Grace-Period Reclamation**. The project is a Java research prototype for allocating scarce university laboratory resources such as systems, instruments, seats, or equipment. It is designed to compare a proposed allocation algorithm against simpler baselines, prevent double booking under concurrent load, recover unused reservations after no-shows, and demonstrate multiple Java syllabus concepts in one integrated system.

## 2. One-Line Problem Statement

University laboratories have limited resources, many students/faculty compete for overlapping time slots, and simple first-come-first-served booking can create unfair access, low utilization, and manual recovery problems when users do not show up.

## 3. Current Solution Summary

This project solves the problem with:

- A Spring Boot backend for authentication, catalog management, booking requests, allocation runs, confirmation, waitlist, technician workflows, and experiments.
- A core Java allocation engine that supports three strategies: `FCFS`, `STATIC_PRIORITY`, and `DFW-GPR`.
- A PostgreSQL database with Flyway migrations and exclusion constraints to prevent overlapping active bookings.
- Hibernate/JPA entities and repositories for persistent domain data.
- A JavaFX technician desktop console for occupancy, check-in, check-out, maintenance, and return-to-service.
- A legacy Servlet/JSP/EJB WAR module to demonstrate classic Java web technologies.
- A Java RMI federation module for sibling-lab spillover demonstration.
- JUnit/Spring tests and a JMeter 200-client scenario for concurrency validation.

## 4. Repository Structure

```text
main/
  pom.xml
  docker-compose.yml
  Dockerfile
  README.md
  plan.md
  docs/
    ARCHITECTURE.md
    IMPLEMENTATION_PLAN.md
    PROJECT_IMPLEMENTATION_GUIDE.md
    ppt.md
    jmeter/
      README.md
      200-client-confirmation.jmx
  smartlab-core/
  smartlab-api/
  smartlab-federation/
  smartlab-legacy-web/
  smartlab-desktop/
```

## 5. Maven Module Responsibilities

| Module | Packaging | Main Responsibility |
| --- | --- | --- |
| `smartlab-core` | JAR | Pure Java domain model, allocation strategies, scoring, fairness metrics, workload generation, and experiment runner. |
| `smartlab-api` | Spring Boot JAR | REST API, security, persistence, database migrations, booking lifecycle, allocation experiments, waitlist, technician endpoints. |
| `smartlab-federation` | JAR | Java RMI contract and prototype spillover across sibling lab nodes. |
| `smartlab-legacy-web` | WAR | Servlet/JSP/EJB demonstration for walk-in registration and JDBC occupancy reporting. |
| `smartlab-desktop` | JavaFX app | Desktop technician console consuming the Spring API. |

## 6. Build Architecture

The root `pom.xml` is a Maven parent project:

- Parent: `org.springframework.boot:spring-boot-starter-parent:3.4.13`.
- Java version: `22`.
- JavaFX version: `23.0.2`.
- JWT library version: `jjwt 0.12.6`.
- Modules are built together from the parent with Maven Wrapper.

The project can be built without globally installed Maven because `mvnw` and `mvnw.cmd` are committed.

## 7. Backend Technology Stack

| Layer | Technology | Where Used |
| --- | --- | --- |
| REST API | Spring Boot Web | `smartlab-api/src/main/java/com/smartlab/api/api` |
| Security | Spring Security, JWT, BCrypt | `smartlab-api/src/main/java/com/smartlab/api/security` |
| ORM | Hibernate/JPA | `smartlab-api/src/main/java/com/smartlab/api/domain` |
| Database | PostgreSQL 16 | `docker-compose.yml`, `application.yml` |
| Migration | Flyway | `smartlab-api/src/main/resources/db/migration` |
| Validation | Jakarta Bean Validation | request DTO records in API package |
| API docs | Springdoc OpenAPI/Swagger UI | `/swagger-ui.html` |
| Scheduling | Spring `@Scheduled` | `BookingLifecycleService.reclaimExpiredBookings` |
| Testing | JUnit 5, Spring Boot Test, Spring Security Test | `src/test/java` |

## 8. Frontend / Client Technology Stack

This repository does not contain a modern web frontend such as React or Angular. It has two user-facing client artifacts:

| Client | Technology | Purpose |
| --- | --- | --- |
| Technician console | JavaFX + FXML | Desktop UI for lab staff to see occupancy, check users in/out, place resources in maintenance, and return resources to service. |
| Legacy web portal | Servlet + JSP + EJB | Java EE demonstration for walk-in booking and read-only JDBC occupancy reporting. |

## 9. Database and Persistence Architecture

The database is PostgreSQL. Flyway migrations create and evolve the schema.

Important migrations:

- `V1__initial_schema.sql`: creates the early `users`, `user_roles`, and `bookings` tables, plus a PostgreSQL `EXCLUDE USING gist` constraint for non-overlapping active intervals.
- `V2__catalog_security_and_maintenance.sql`: extends catalog/security and maintenance support.
- `V3__foundation_domain_extensions.sql`: adds foundation domain fields.
- `V4__seed_foundation_data.sql`: seeds foundation data and demo users.
- `V5__concurrency_safe_confirmation.sql`: adds `booking_decision_audits` and active booking overlap protection for `booking_requests`.
- `V6__allocation_reclamation_and_waitlist.sql`: upgrades overlap protection to include `CONFIRMED` and `CHECKED_IN`, and adds `waitlist_entries`, `notifications`, and `allocation_runs`.

Key correctness concept:

```text
PostgreSQL exclusion constraint:
For the same resource, time ranges cannot overlap when status is CONFIRMED or CHECKED_IN.
```

This is important because JVM locks work only inside one API process, while the database constraint still protects correctness if multiple API instances run.

## 10. Main Domain Model

### API Persistent Domain

| File / Entity | Responsibility |
| --- | --- |
| `User.java` | User identity, email, password hash, role, department, certifications. |
| `Role.java` | Role enum: student/faculty/technician/admin style access model. |
| `Department.java` | Academic department. |
| `Lab.java` | Laboratory location and department ownership. |
| `ResourceItem.java` | Bookable lab resource with type, capacity, prerequisites, status, and required certifications. |
| `ResourceType.java` | Resource type enum. |
| `ResourceStatus.java` | Availability state such as available or maintenance. |
| `Certification.java` | Skill/certification required for resource use. |
| `MaintenanceWindow.java` | Planned unavailable time for a resource. |
| `MaintenanceLog.java` | Technician maintenance event record. |
| `BookingRequest.java` | Operational booking request with user, resource, time interval, priority, purpose, status, and version. |
| `BookingRequestStatus.java` | Booking lifecycle status enum: pending, confirmed, checked-in, completed, expired, waitlisted, etc. |
| `BookingDecisionAudit.java` | Persistent audit of confirmation decisions. |
| `UsageLog.java` | Check-in/check-out usage record used for fairness calculations. |
| `WaitlistEntry.java` | Persistent waitlist priority, creation time, offered time, and offer expiry. |
| `Notification.java` | In-app notification for expired bookings and waitlist offers. |
| `RefreshToken.java` | Hashed refresh token state for rotating login sessions. |
| `AllocationRun.java` | Persisted experiment result with strategy, seed, policy JSON, workload JSON, and result JSON. |

### Core Algorithm Domain

| File | Responsibility |
| --- | --- |
| `core/domain/BookingRequest.java` | Immutable record used by allocation algorithms. |
| `BookingInterval.java` | Existing confirmed/check-in interval used for conflict checks. |
| `AllocationDecision.java` | Output of allocation policy: request id, status, score, reason. |
| `AllocationStatus.java` | Accepted/rejected statuses for core algorithm decisions. |
| `PriorityClass.java` | Priority weights used in scoring. |

## 11. Backend Package Responsibilities

### API Controllers

| File | Endpoint Area | Responsibility |
| --- | --- | --- |
| `AuthController.java` | `/api/auth` | Register, login, refresh, logout. |
| `BookingRequestController.java` | `/api/booking-requests` | Create/read booking requests and admin confirmation. |
| `AllocationController.java` | `/api/allocation` | Run batch allocation, run experiments, read persisted experiment runs. |
| `LabController.java` | `/api/labs` | Read and admin-manage labs. |
| `ResourceItemController.java` | `/api/resources` | Read/admin-manage resources and find compatible resources. |
| `CertificationController.java` | `/api/certifications` | Admin-manage certifications and assign them to users/resources. |
| `MaintenanceWindowController.java` | `/api/resources/{resourceId}/maintenance-windows` | Admin-create maintenance windows. |
| `TechnicianController.java` | `/api/technician` | Occupancy, check-in, check-out, maintenance, return-to-service. |
| `WaitlistController.java` | `/api/waitlist` | Accept waitlist offer and read notifications. |
| `ApiExceptionHandler.java` | Global | Converts common exceptions into HTTP responses. |

### API Services

| File | Responsibility |
| --- | --- |
| `FoundationService.java` | User registration, lab/resource CRUD logic, booking creation, certification and maintenance checks. |
| `CatalogSecurityService.java` | Supports authorization decisions around catalog access. |
| `AllocationBatchService.java` | Converts pending database bookings into core requests, runs selected policy, confirms accepted bookings, waitlists rejected/conflicting bookings. |
| `AllocationExperimentService.java` | Runs deterministic synthetic workloads across allocation strategies and persists results. |
| `BookingConfirmationService.java` | Admin-only confirmation pipeline with resource lock, transaction, overlap query, certification check, maintenance check, DB flush, and audit. |
| `ResourceLockCoordinator.java` | Per-resource `ReentrantLock` coordinator to reduce local race contention. |
| `BookingLifecycleService.java` | Technician check-in/out, usage logs, no-show expiry, waitlist offers, notification creation. |
| `JwtService.java` | Issues and validates JWT access tokens. |
| `RefreshTokenService.java` | Issues, hashes, rotates, consumes, and revokes refresh tokens. |
| `SecurityUserDetailsService.java` | Loads users for Spring Security authentication. |
| `JwtAuthenticationFilter.java` | Reads Bearer tokens and sets authenticated principal. |
| `SecurityConfig.java` | Security filter chain, password encoder, authorization foundation. |

## 12. Core Algorithm Files

| File | What It Does |
| --- | --- |
| `AllocationStrategy.java` | Interface implemented by all allocation policies. |
| `AllocationStrategies.java` | Factory that returns `FCFS`, `STATIC_PRIORITY`, or `DFW-GPR` by name. |
| `AllocationPolicy.java` | Configurable weights: fairness weight, equipment-fit bonus, conflict penalty. |
| `AllocationScorer.java` | Computes DFW-GPR score. |
| `DfwGprAllocationStrategy.java` | Uses DFW-GPR scoring inside weighted interval scheduling. |
| `WeightedIntervalAllocationStrategy.java` | Selects maximum-value non-overlapping requests per resource using dynamic programming. |
| `FcfsAllocationStrategy.java` | First-come-first-served baseline. |
| `StaticPriorityAllocationStrategy.java` | Priority-only baseline using weighted interval selection. |
| `UsageSnapshot.java` | Map of requester id to recent usage minutes. |
| `FairnessMetrics.java` | Computes Jain's fairness index. |
| `SyntheticWorkloadGenerator.java` | Creates deterministic fixed-seed workloads for experiments. |
| `ExperimentRunner.java` | Runs strategies, calculates metrics, and returns experiment results. |
| `ExperimentResult.java` | Result record for strategy, accepted/rejected count, utilization, wait, latency, fairness. |
| `WorkloadSpec.java` | Experiment input: seed, request count, resource count, requester count, horizon, durations, incompatible rate. |

## 13. DFW-GPR Algorithm

DFW-GPR calculates a score for every eligible booking request:

```text
score = priorityWeight + fairnessBonus + equipmentFitBonus - conflictPenalty
fairnessBonus = fairnessWeight * (1 - requesterRecentUsage / maximumRecentUsage)
```

Implemented in:

- `AllocationScorer.java`
- `DfwGprAllocationStrategy.java`
- `WeightedIntervalAllocationStrategy.java`

Meaning:

- `priorityWeight`: gives academic/business priority to important requests.
- `fairnessBonus`: gives more help to users with lower recent usage.
- `equipmentFitBonus`: rewards requests that satisfy resource compatibility.
- `conflictPenalty`: allows policy tuning when conflicts exist.

Important limitation:

The weights are configurable research parameters. They should be presented as evaluated prototype weights, not as universally optimal values.

## 14. Weighted Interval Scheduling Concept

The project uses weighted interval scheduling for each resource independently.

Concept:

- Sort requests by end time.
- For each request, decide whether including it gives a better total score than excluding it.
- Only compatible, non-overlapping intervals can be selected together.
- The result is the maximum-score non-overlapping set for that resource.

Why it matters:

Simple greedy allocation can accept a locally attractive request and block a better total combination. Weighted interval scheduling makes a stronger optimization decision for time-slot conflicts.

Implementation:

- `WeightedIntervalAllocationStrategy.allocate(...)`
- `WeightedIntervalAllocationStrategy.selectOptimal(...)`
- `WeightedIntervalAllocationStrategy.findPredecessor(...)`

## 15. Booking Correctness Model

The project uses layered correctness:

1. API receives booking request as `PENDING`.
2. Allocation policy proposes accepted/rejected decisions.
3. Accepted decisions still go through `BookingConfirmationService`.
4. `ResourceLockCoordinator` applies a per-resource JVM lock.
5. Transaction locks overlapping rows using repository query.
6. PostgreSQL exclusion constraint rejects active overlap as the final authority.
7. Hibernate `@Version` protects concurrent updates to the same booking.
8. A successful confirmation writes `BookingDecisionAudit`.

This design is stronger than relying only on application memory because database constraints still protect correctness across multiple backend instances.

## 16. End-to-End Booking Flow

```text
User logs in
  -> POST /api/auth/login

User creates booking request
  -> POST /api/booking-requests
  -> FoundationService validates resource availability, certifications, maintenance window
  -> BookingRequest saved as PENDING

Admin runs allocation
  -> POST /api/allocation/batch
  -> AllocationBatchService maps DB bookings to core model
  -> FCFS / STATIC_PRIORITY / DFW-GPR strategy runs
  -> Accepted requests go to BookingConfirmationService
  -> Rejected/conflicting requests go to waitlist

Technician operates lab
  -> GET /api/technician/occupancy
  -> POST /api/technician/bookings/{id}/check-in
  -> POST /api/technician/bookings/{id}/check-out

No-show recovery
  -> BookingLifecycleService scheduled job expires late unchecked bookings
  -> Waitlist offer is created
  -> User accepts via POST /api/waitlist/{bookingId}/accept
```

## 17. Grace-Period Reclamation

Implemented in `BookingLifecycleService.reclaimExpiredBookings`.

Behavior:

- A `CONFIRMED` booking must be checked in by `requestedStart + graceMinutes`.
- If no check-in is recorded, the booking becomes `EXPIRED`.
- The original user receives a notification.
- The system searches waitlisted bookings for the same resource and overlapping interval.
- The highest-priority earliest waitlist candidate receives a finite offer.
- If the user accepts before expiry, confirmation reuses the same concurrency-safe confirmation pipeline.

Configured by:

- `SMARTLAB_GRACE_MINUTES`
- `SMARTLAB_WAITLIST_OFFER_MINUTES`
- `SMARTLAB_RECLAMATION_DELAY_MS`

## 18. Security Model

Security features:

- Public registration can only create `STUDENT` accounts.
- Elevated users are seeded/admin-provisioned.
- Passwords are encoded with BCrypt.
- Login returns short-lived JWT access token and rotating refresh token.
- Refresh tokens are stored as hashes.
- Logout revokes refresh token.
- REST endpoints use role-based authorization.
- JWT Bearer token is read by `JwtAuthenticationFilter`.

Seed accounts from README:

- `student@smartlab.local`
- `faculty@smartlab.local`
- `technician@smartlab.local`
- `admin@smartlab.local`
- Password for seeded demo accounts: `password`

Production warning:

- Replace development JWT secret.
- Use HTTPS.
- Change demo passwords.
- Use proper secret management.

## 19. API Endpoint Summary

| Method | Endpoint | Role / Use |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Public student registration. |
| `POST` | `/api/auth/login` | Login and token issue. |
| `POST` | `/api/auth/refresh` | Rotate refresh token. |
| `POST` | `/api/auth/logout` | Revoke refresh token. |
| `GET` | `/api/labs` | Authenticated read. |
| `POST/PUT/DELETE` | `/api/labs` | Admin catalog management. |
| `GET` | `/api/resources` | Authenticated read. |
| `GET` | `/api/resources/compatible` | Find resources matching user certification and available interval. |
| `POST/PUT/DELETE` | `/api/resources` | Admin resource management. |
| `POST` | `/api/certifications` | Admin create certification. |
| `POST` | `/api/certifications/users/{userId}/{certificationId}` | Admin assign certification to user. |
| `POST` | `/api/certifications/resources/{resourceId}/{certificationId}` | Admin assign resource requirement. |
| `POST` | `/api/resources/{resourceId}/maintenance-windows` | Admin maintenance window. |
| `POST` | `/api/booking-requests` | Authenticated booking request creation. |
| `GET` | `/api/booking-requests/{id}` | Owner/admin read. |
| `POST` | `/api/booking-requests/{id}/confirm` | Admin manual confirmation. |
| `POST` | `/api/allocation/batch` | Admin batch allocation. |
| `POST` | `/api/allocation/experiments` | Admin deterministic strategy experiment. |
| `GET` | `/api/allocation/runs` | Admin read persisted experiment runs. |
| `GET` | `/api/technician/occupancy` | Technician/admin occupancy. |
| `POST` | `/api/technician/bookings/{id}/check-in` | Technician/admin check-in. |
| `POST` | `/api/technician/bookings/{id}/check-out` | Technician/admin check-out. |
| `POST` | `/api/technician/resources/{id}/maintenance` | Technician/admin mark maintenance. |
| `POST` | `/api/technician/resources/{id}/return-to-service` | Technician/admin mark available. |
| `POST` | `/api/waitlist/{bookingId}/accept` | Waitlisted requester accepts offer. |
| `GET` | `/api/waitlist/notifications` | User reads notifications. |
| `GET` | `/actuator/health` | Health check. |
| `GET` | `/swagger-ui.html` | Swagger UI. |

## 20. Federation / RMI Module

| File | Responsibility |
| --- | --- |
| `RemoteAllocationService.java` | Java RMI remote interface. |
| `FederatedAllocationRequest.java` | Serializable request sent to a sibling lab. |
| `FederatedAllocationResponse.java` | Serializable response from a sibling lab. |
| `RmiLabNode.java` | Remote lab node implementation. |
| `RmiSpilloverClient.java` | Client that tries sibling nodes with timeout/circuit-breaker behavior. |
| `VirtualRmiLabCluster.java` | Two-node demo cluster for prototype federation. |

Concept:

If a request cannot be served locally, it can be sent to a sibling lab node. A distance penalty can be applied so local allocation remains preferred unless remote allocation is meaningfully useful.

Prototype boundary:

The RMI demo is not a production distributed booking store. It demonstrates Java networking and federation behavior.

## 21. JavaFX Desktop Module

| File | Responsibility |
| --- | --- |
| `TechnicianConsoleApplication.java` | JavaFX application launcher. |
| `TechnicianConsoleController.java` | UI event handling for refresh, check-in, check-out, maintenance, and return-to-service. |
| `TechnicianApiClient.java` | HTTP client that calls technician API endpoints using JWT. |
| `technician-console.fxml` | FXML UI layout. |

The JavaFX app is a real client for technician workflows. It should use a valid technician/admin JWT.

## 22. Legacy Web Module

| File | Responsibility |
| --- | --- |
| `WalkInRegistrationServlet.java` | Servlet for walk-in request submission through the Spring API. |
| `RawJdbcOccupancyServlet.java` | Read-only raw JDBC occupancy report. |
| `LegacyBookingFacade.java` | EJB facade interface. |
| `LegacyBookingFacadeBean.java` | Stateless EJB facade implementation. |
| `portal.jsp` | JSP portal page. |
| `web.xml` | Servlet deployment descriptor. |

Boundary decision:

The Spring API is the operational writer. The raw JDBC servlet is reporting-only so legacy code does not bypass booking correctness.

## 23. Tests and Evaluation Artifacts

| Test / Artifact | Purpose |
| --- | --- |
| `DfwGprAllocationStrategyTest.java` | Core algorithm behavior. |
| `FederatedAllocationRequestTest.java` | Federation serialization/contract behavior. |
| `JwtServiceTest.java` | JWT behavior. |
| `RefreshTokenServiceTest.java` | Refresh-token rotation/revocation behavior. |
| `UserRepositoryTest.java` | Repository persistence behavior. |
| `SecurityIntegrationTest.java` | API security behavior. |
| `ConcurrentConfirmationIntegrationTest.java` | Confirms at most one overlapping booking under concurrent calls. |
| `docs/jmeter/200-client-confirmation.jmx` | 200-client confirmation load/concurrency scenario. |

## 24. Current Novelty

The novelty is the **combination** of mechanisms in a university laboratory allocation setting:

- Dynamic usage-aware fairness instead of only FCFS.
- Weighted interval scheduling instead of only greedy conflict handling.
- Grace-period reclamation to recover no-show reservations.
- Persistent waitlist and finite offer windows.
- Database-backed overlap correctness using PostgreSQL exclusion constraints.
- Deterministic experiments comparing `FCFS`, `STATIC_PRIORITY`, and `DFW-GPR` on the same workload seed.
- Persisted experiment runs for replayable evaluation.
- Local-first RMI spillover to sibling lab nodes.
- Syllabus integration: Spring, Hibernate, PostgreSQL, multithreading, JavaFX, Servlet/JSP/EJB, JDBC, RMI, JUnit, JMeter.

Do not claim that weighted interval scheduling, fairness metrics, or no-show handling are individually new. The defensible contribution is their evaluated integration for smart lab resource allocation.

## 25. Prior Work and Research Basis

### IEEE / Related Systems

| Prior Work | What It Proposed | How This Project Differs |
| --- | --- | --- |
| **The Design and Implementation of Laboratory Equipments Management System in University Based on Internet of Things**, IEEE Xplore, document 6322702. Source: https://ieeexplore.ieee.org/document/6322702 | Focuses on laboratory equipment management using IoT ideas. | This project focuses on fair time-slot allocation, concurrency-safe confirmation, waitlist recovery, and experiment comparison, not only equipment tracking/management. |
| **Design of Laboratory Equipment Management Cabinet System Based on STM32 and Wechat Applet**, IEEE Xplore, document 10873220. Source: https://ieeexplore.ieee.org/document/10873220 | Focuses on physical equipment cabinet management with embedded/controller and applet interaction. | This project is software allocation and lifecycle management across users/resources; it can later integrate IoT cabinets as resource-status inputs. |
| **Design of an Innovative Campus Remote Seat Booking System for Smart Learning Environment**, IEEE Xplore, document 9973023. Source: https://ieeexplore.ieee.org/document/9973023/ | Focuses on remote seat booking for campus smart learning environments. | This project generalizes beyond seats to lab resources, adds fairness-aware allocation, experiment metrics, no-show recovery, and database-level conflict correctness. |
| **PredictiveOps: Advanced Predictive Maintenance System for Industrial Machinery**, IEEE Xplore, 2025 conference, DOI `10.1109/ICECET63943.2025.11472066`. Source: https://ieeexplore.ieee.org/abstract/document/11472066 | Uses ML/IoT for predictive maintenance and anomaly detection. | This project currently has maintenance windows/logs but no ML model. A future AI extension can add predictive no-show and maintenance-risk scoring. |
| **Machine Learning-Driven QoS Optimization for IoT in OneM2M**, IEEE Xplore, 2025 FiCloud, DOI `10.1109/FiCloud66139.2025.00023`. Source: https://ieeexplore.ieee.org/abstract/document/11205217/ | Uses ML for traffic/resource optimization in IoT. | This project uses deterministic policy scoring today; AI can be added carefully as an input signal, while keeping final allocation explainable and auditable. |

### Algorithm and Fairness Research

| Prior Work | What It Contributes | Use in This Project |
| --- | --- | --- |
| Weighted interval scheduling dynamic programming, commonly described as selecting maximum-weight compatible intervals. Reference example: https://dpvis.readthedocs.io/en/latest/examples/wis/ | Defines the optimization pattern for selecting non-overlapping intervals with maximum total weight. | Implemented in `WeightedIntervalAllocationStrategy.java` per resource. |
| **A Quantitative Measure of Fairness and Discrimination for Resource Allocation in Shared Computer Systems**, Jain, Chiu, Hawe, DEC TR-301, 1984. Source: https://www.cs.wustl.edu/~jain/papers/fairness.htm | Introduces Jain's fairness index for resource allocation fairness. | Implemented in `FairnessMetrics.java` for experiment reporting. |
| **Appointment Scheduling with No-Shows and Overbooking**, Zacharias and Pinedo, Production and Operations Management, 2014. DOI `10.1111/poms.12065`. Source: https://onlinelibrary.wiley.com/doi/pdf/10.1111/poms.12065 | Studies no-show appointment scheduling and overbooking. | This project handles no-shows without overbooking: it expires unchecked bookings and re-offers the slot through waitlist. |
| **Multi-class, multi-resource advance scheduling with no-shows, cancellations and overbooking**, Computers & Operations Research, 2016. DOI `10.1016/j.cor.2015.09.004`. Source: https://www.sciencedirect.com/science/article/abs/pii/S0305054815002142 | Models dynamic stochastic scheduling with multiple resources, cancellations, no-shows, and overbooking. | This project is a deterministic prototype with real API/database enforcement and bounded waitlist recovery. |
| **Position: Scarce Resource Allocations That Rely On Machine Learning Should Be Randomized**, ICML/PMLR 2024. Source: https://proceedings.mlr.press/v235/jain24a.html | Warns that ML-based scarce resource allocation raises fairness issues and may require randomization. | If AI is added, this project should keep deterministic audit trails, bias checks, and optionally randomized tie-breaking for equal-score cases. |

## 26. Current System vs Prior Work

| Dimension | Many Existing Systems | This Project |
| --- | --- | --- |
| Resource model | Often inventory/equipment tracking or simple booking. | Bookable lab resources with status, maintenance, certification requirements, and active interval constraints. |
| Allocation policy | Often FCFS or manual approval. | Compares FCFS, static priority, and DFW-GPR. |
| Fairness | Often implicit or absent. | Dynamic usage-based fairness bonus plus Jain fairness metric in experiments. |
| Conflict prevention | Often application-level checks only. | JVM lock + transactional overlap check + PostgreSQL exclusion constraint. |
| No-show handling | Often manual cancellation or overbooking. | Grace-period expiry and waitlist re-offer without overbooking. |
| Evaluation | Often system demonstration only. | Fixed-seed synthetic workload and persisted experiment runs. |
| Distributed labs | Usually single site. | Prototype RMI sibling-lab spillover. |
| Clients | Web/mobile dashboards common. | REST API, JavaFX console, legacy Servlet/JSP/EJB demo. |

## 27. Can AI Be Added?

Yes. AI can be added, but it should be added as a **decision-support signal**, not as the final authority.

Best AI additions for this project:

1. **No-show risk prediction**: predict whether a confirmed booking is likely to miss check-in.
2. **Smart waitlist ranking**: improve waitlist priority using urgency, fairness, and predicted acceptance probability.
3. **Resource demand forecasting**: predict busy hours/resources from historical bookings.
4. **Predictive maintenance risk**: predict which resources may need maintenance based on usage and maintenance logs.
5. **Natural-language admin assistant**: summarize allocation runs and explain why requests were accepted/rejected.

Recommended first AI feature:

**No-show Risk Prediction + AI-assisted DFW-GPR scoring**

Reason:

- The current system already stores users, bookings, check-in/out logs, statuses, and timestamps.
- No-show prediction directly improves the existing grace-period/waitlist workflow.
- It can be implemented without changing the core correctness guarantee.
- It gives a strong presentation novelty: fairness-aware allocation with AI-assisted no-show recovery.

## 28. Proposed AI Architecture

```text
Booking history + usage logs
  -> Feature extraction
  -> AI no-show risk model
  -> noShowRisk score between 0.0 and 1.0
  -> AI-aware allocation scorer
  -> normal confirmation pipeline
  -> audit stores score and explanation
```

Important rule:

The AI model should never directly confirm overlapping bookings. The final booking must still go through `BookingConfirmationService` and PostgreSQL constraints.

## 29. AI Feature Design

### Feature Name

`AI_NO_SHOW_AWARE_DFW_GPR`

### New Idea

Add a no-show risk factor to the scoring formula:

```text
aiScore = priorityWeight
        + fairnessBonus
        + equipmentFitBonus
        - conflictPenalty
        - (noShowRisk * noShowPenaltyWeight)
```

Meaning:

- A user with high no-show risk is not automatically rejected.
- Their score is slightly reduced so reliable, fair usage is rewarded.
- The waitlist and grace-period recovery still protect utilization if a no-show happens.

Ethical/fairness control:

- Do not use protected attributes such as gender, caste, religion, race, or disability.
- Use transparent operational signals: past check-in delay, completed bookings, recent no-shows, request lead time, resource type, time of day.
- Store model version and explanation in audit records.
- Compare AI-assisted strategy against non-AI DFW-GPR using the same experiment seed.

## 30. AI Coding Implementation Plan

### Phase AI-1: Add No-Show Risk Service

Create package:

```text
smartlab-api/src/main/java/com/smartlab/api/ai/
```

Add:

```text
NoShowRiskService.java
NoShowRiskFeatures.java
RuleBasedNoShowRiskService.java
```

Start with rule-based scoring first. This is acceptable because it creates the interface and audit path before training a real ML model.

Example interface:

```java
package com.smartlab.api.ai;

import com.smartlab.api.domain.BookingRequest;

public interface NoShowRiskService {
    NoShowRiskFeatures featuresFor(BookingRequest booking);
    double riskFor(BookingRequest booking);
}
```

Example feature record:

```java
package com.smartlab.api.ai;

public record NoShowRiskFeatures(
        long completedBookings,
        long expiredBookings,
        long averageCheckInDelayMinutes,
        long requestLeadTimeMinutes,
        int hourOfDay
) { }
```

Example rule-based implementation:

```java
package com.smartlab.api.ai;

import com.smartlab.api.domain.BookingRequest;
import com.smartlab.api.domain.BookingRequestStatus;
import com.smartlab.api.repository.BookingRequestRepository;
import com.smartlab.api.repository.UsageLogRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class RuleBasedNoShowRiskService implements NoShowRiskService {
    private final BookingRequestRepository bookings;
    private final UsageLogRepository usageLogs;

    public RuleBasedNoShowRiskService(BookingRequestRepository bookings, UsageLogRepository usageLogs) {
        this.bookings = bookings;
        this.usageLogs = usageLogs;
    }

    @Override
    public NoShowRiskFeatures featuresFor(BookingRequest booking) {
        var userBookings = bookings.findByUserId(booking.getUser().getId());
        long completed = userBookings.stream()
                .filter(item -> item.getStatus() == BookingRequestStatus.COMPLETED)
                .count();
        long expired = userBookings.stream()
                .filter(item -> item.getStatus() == BookingRequestStatus.EXPIRED)
                .count();
        long leadTime = Duration.between(Instant.now(), booking.getRequestedStart()).toMinutes();
        int hour = booking.getRequestedStart().atZone(java.time.ZoneOffset.UTC).getHour();
        return new NoShowRiskFeatures(completed, expired, 0, leadTime, hour);
    }

    @Override
    public double riskFor(BookingRequest booking) {
        NoShowRiskFeatures f = featuresFor(booking);
        double risk = 0.10;
        risk += Math.min(0.50, f.expiredBookings() * 0.10);
        if (f.completedBookings() >= 5) risk -= 0.10;
        if (f.requestLeadTimeMinutes() < 60) risk += 0.05;
        return Math.max(0.0, Math.min(1.0, risk));
    }
}
```

Repository method needed in `BookingRequestRepository.java`:

```java
List<BookingRequest> findByUserId(UUID userId);
```

### Phase AI-2: Add AI Policy Fields

Extend `AllocationPolicy.java` carefully:

Current:

```java
public record AllocationPolicy(double fairnessWeight, double equipmentFitBonus, double conflictPenalty)
```

Proposed:

```java
public record AllocationPolicy(
        double fairnessWeight,
        double equipmentFitBonus,
        double conflictPenalty,
        double noShowPenaltyWeight
) {
    public static final AllocationPolicy DEFAULT = new AllocationPolicy(30.0, 10.0, 0.0, 0.0);
    public static final AllocationPolicy AI_DEFAULT = new AllocationPolicy(30.0, 10.0, 0.0, 15.0);
}
```

Compatibility note:

Because this changes a public record constructor, update all code/tests that create `AllocationPolicy`.

### Phase AI-3: Add AI-Aware Scorer

Add in `smartlab-core` if the AI score is passed as a value:

```java
public static double scoreWithNoShowRisk(
        BookingRequest request,
        UsageSnapshot usageSnapshot,
        AllocationPolicy policy,
        double noShowRisk
) {
    return score(request, usageSnapshot, policy)
            - (noShowRisk * policy.noShowPenaltyWeight());
}
```

However, `smartlab-core` is currently pure algorithm code and does not know database entities. Keep ML/data fetching inside `smartlab-api`, and pass only numeric risk values into core.

### Phase AI-4: Add AI Strategy Adapter in API

Option A, lowest-risk:

- Keep core strategies unchanged.
- In `AllocationBatchService`, when strategy is `AI_DFW_GPR`, calculate no-show risk and create a score map.
- Use a new weighted interval strategy that accepts an external score map.

New core class:

```text
smartlab-core/src/main/java/com/smartlab/core/algorithm/ExternalScoreAllocationStrategy.java
```

Example:

```java
package com.smartlab.core.algorithm;

import com.smartlab.core.domain.BookingRequest;

import java.util.Map;
import java.util.UUID;

public final class ExternalScoreAllocationStrategy extends WeightedIntervalAllocationStrategy {
    public ExternalScoreAllocationStrategy(String name, Map<UUID, Double> scores) {
        super(name, request -> scores.getOrDefault(request.requestId(), 0.0));
    }
}
```

Then in `AllocationBatchService`:

```java
if ("AI_DFW_GPR".equalsIgnoreCase(strategy)) {
    Map<UUID, Double> scores = pending.stream().collect(Collectors.toMap(
            BookingRequest::getId,
            booking -> {
                double base = AllocationScorer.score(toCore(booking), usage, policy);
                double risk = noShowRiskService.riskFor(booking);
                return base - (risk * policy.noShowPenaltyWeight());
            }
    ));
    strategyObject = new ExternalScoreAllocationStrategy("AI_DFW_GPR", scores);
}
```

### Phase AI-5: Persist AI Audit Details

Add fields to `booking_decision_audits` or create a new table:

```sql
alter table booking_decision_audits add column model_name varchar(100);
alter table booking_decision_audits add column model_version varchar(50);
alter table booking_decision_audits add column ai_score double precision;
alter table booking_decision_audits add column ai_explanation varchar(1000);
```

Better long-term design:

```text
allocation_ai_explanations
  id
  booking_request_id
  model_name
  model_version
  risk_score
  feature_json
  explanation
  created_at
```

### Phase AI-6: Add Experiment Comparison

Update `AllocationExperimentService` and `ExperimentRunner` to include:

```text
FCFS
STATIC_PRIORITY
DFW-GPR
AI_DFW_GPR
```

Metrics to compare:

- Accepted count
- Rejected count
- Utilization
- Average wait
- Allocation latency
- Jain fairness index
- Expired/no-show count
- Waitlist recovery count

### Phase AI-7: Optional Real ML Model

After enough historical data exists:

- Export training data from `booking_requests`, `usage_logs`, and `maintenance_logs`.
- Train a simple logistic regression, random forest, or gradient boosting model in Python.
- Export predictions through a small service endpoint or ONNX model.
- Java can call the model service or run ONNX locally.

Recommended for presentation:

- Implement rule-based AI now.
- Present ML model training as future enhancement.
- This avoids fake accuracy claims when no real training dataset exists.

## 31. AI Novelty Statement for PPT

Proposed novelty with AI:

**AI-assisted DFW-GPR adds a no-show risk signal to fairness-aware resource allocation while preserving deterministic auditability and database-enforced safety.**

This is better than replacing the algorithm with a black-box model because:

- The allocation remains explainable.
- The final booking constraint remains mathematically enforced by PostgreSQL.
- The AI signal can be tested against non-AI DFW-GPR using the same workload seed.
- Bias/fairness can be audited.

## 32. Implementation Phases Completed Until Now

From `docs/IMPLEMENTATION_PLAN.md`:

| Phase | Status | Work Completed |
| --- | --- | --- |
| Phase 0: Foundation | Complete | Maven modules, architecture docs, allocation strategies, booking overlap foundation, PostgreSQL/Docker/Flyway setup. |
| Phase 1: Core domain and security | Complete | Department/lab/resource/certification/maintenance/refresh-token entities, BCrypt login, rotating refresh tokens, role endpoints, catalog APIs, compatible-resource search. |
| Phase 2: Allocation experiments | Complete | Fixed-seed synthetic workload generator, persisted allocation runs, metrics for utilization, average wait, latency, acceptance/rejection, Jain fairness. |
| Phase 3: Federation and recovery | Complete prototype | Two virtual RMI lab nodes, sibling spillover, timeout/circuit breaker, local fallback, persistent waitlist, notifications. |
| Phase 4: Syllabus clients and validation | Complete artifacts | JavaFX console, legacy WAR, Servlet/JSP/EJB/JDBC demo, JMeter 200-client scenario, reproducible figure inputs. |
| Proposed Phase AI | Not yet implemented | No-show risk scoring, AI-aware DFW-GPR, AI audit explanations, AI strategy experiments. |

## 33. Concepts Used

| Concept | Implementation |
| --- | --- |
| OOP | Domain entities, services, strategy classes, records/enums. |
| Strategy pattern | `AllocationStrategy` with FCFS/static/DFW-GPR implementations. |
| Dynamic programming | `WeightedIntervalAllocationStrategy`. |
| Fairness metric | `FairnessMetrics` using Jain's fairness index. |
| REST architecture | Spring Boot controllers. |
| ORM | Hibernate/JPA entities and repositories. |
| Database constraints | PostgreSQL GiST exclusion constraint for non-overlap. |
| Transactions | `BookingConfirmationService` transaction template. |
| Multithreading | Resource locks, concurrent tests, experiment execution. |
| Security | JWT, refresh tokens, BCrypt, RBAC. |
| Scheduling | Spring scheduled grace-period reclamation. |
| Desktop UI | JavaFX/FXML. |
| Legacy Java web | Servlet, JSP, EJB, JDBC. |
| Distributed Java | RMI federation. |
| Testing | JUnit, Spring integration tests, JMeter. |
| DevOps | Docker Compose, Dockerfile, Maven Wrapper. |

## 34. Commands to Build, Run, Test, and Check

Run commands from:

```powershell
cd C:\Users\punee\Desktop\MY-PROJECTS\Projects\JAVA\main
```

### Start PostgreSQL Only

```powershell
docker compose up -d postgres
```

### Build and Run All Tests

```powershell
.\mvnw.cmd clean verify
```

Faster test-only command:

```powershell
.\mvnw.cmd test
```

### Run Only Core Tests

```powershell
.\mvnw.cmd -pl smartlab-core test
```

### Run Only API Tests

```powershell
.\mvnw.cmd -pl smartlab-api test
```

### Package Without Tests

```powershell
.\mvnw.cmd package -DskipTests
```

### Start Spring Boot Backend Locally

Make sure PostgreSQL is running, then:

```powershell
.\mvnw.cmd -pl smartlab-api spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

Health check:

```powershell
curl http://localhost:8080/actuator/health
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

### Start API and Database with Docker

```powershell
docker compose up --build
```

### Stop Docker Containers

```powershell
docker compose down
```

### Start JavaFX Technician Console

First start the backend, then run:

```powershell
.\mvnw.cmd -pl smartlab-desktop javafx:run
```

The JavaFX client needs an API URL and a valid technician/admin JWT according to its client/controller behavior.

### Build Legacy WAR

```powershell
.\mvnw.cmd -pl smartlab-legacy-web package
```

WAR output:

```text
smartlab-legacy-web/target/smartlab-legacy-web-0.1.0-SNAPSHOT.war
```

Deploy this WAR to a Jakarta EE server such as WildFly for Servlet/JSP/EJB behavior.

### Run 200-Client JMeter Scenario

Prerequisites:

- PostgreSQL running.
- Spring API running.
- One `PENDING` booking created.
- Admin JWT available.
- `bookingId` and `adminJwt` set in `docs/jmeter/200-client-confirmation.jmx`.

Command:

```powershell
cd docs\jmeter
jmeter -n -t 200-client-confirmation.jmx -l results.jtl
```

Expected result:

Only one overlapping request should be confirmed. Other concurrent requests should fail or report conflict/already-transitioned behavior.

## 35. Basic Manual API Demo Commands

### Login as Admin

```powershell
$login = Invoke-RestMethod -Method Post http://localhost:8080/api/auth/login `
  -ContentType "application/json" `
  -Body '{"email":"admin@smartlab.local","password":"password"}'

$adminToken = $login.accessToken
```

### Check Health

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
```

### List Labs

```powershell
Invoke-RestMethod http://localhost:8080/api/labs `
  -Headers @{ Authorization = "Bearer $adminToken" }
```

### List Resources

```powershell
Invoke-RestMethod http://localhost:8080/api/resources `
  -Headers @{ Authorization = "Bearer $adminToken" }
```

### Run Allocation Experiment

```powershell
Invoke-RestMethod -Method Post http://localhost:8080/api/allocation/experiments `
  -Headers @{ Authorization = "Bearer $adminToken" } `
  -ContentType "application/json" `
  -Body '{
    "seed": 42,
    "requestCount": 100,
    "resourceCount": 10,
    "requesterCount": 25,
    "horizonMinutes": 480,
    "minimumDurationMinutes": 30,
    "maximumDurationMinutes": 120,
    "incompatibleRate": 0.10,
    "policy": {
      "fairnessWeight": 30.0,
      "equipmentFitBonus": 10.0,
      "conflictPenalty": 0.0
    }
  }'
```

### Read Persisted Allocation Runs

```powershell
Invoke-RestMethod http://localhost:8080/api/allocation/runs `
  -Headers @{ Authorization = "Bearer $adminToken" }
```

## 36. What to Show in PPT

Suggested slide order:

1. Title and problem statement.
2. Why lab allocation is harder than CRUD booking.
3. System architecture diagram.
4. Module breakdown.
5. Booking lifecycle.
6. DFW-GPR scoring formula.
7. Weighted interval scheduling concept.
8. Database-level concurrency safety.
9. Grace-period reclamation and waitlist.
10. Java concepts used: Spring, Hibernate, RMI, JavaFX, Servlet/JSP/EJB, JDBC, multithreading.
11. Experiment setup and metrics.
12. Current novelty vs prior work.
13. Proposed AI enhancement.
14. Commands/demo flow.
15. Limitations and future work.

## 37. Limitations

- RMI federation is a prototype using virtual/in-memory sibling nodes.
- There is no modern browser frontend in this repository.
- Notifications are persisted in-app; no email/SMS delivery exists.
- AI is not currently implemented in the repository.
- Real ML requires historical data; without data, use a rule-based risk model first.
- Production deployment needs HTTPS, real secrets, stronger account administration, monitoring, and backups.

## 38. Final Presentation Claim

This project is not just a booking CRUD application. It is a research-oriented smart laboratory allocation system that combines fair scoring, weighted interval optimization, transactional confirmation, database-level overlap prevention, technician lifecycle tracking, no-show recovery, waitlist offers, deterministic experiments, RMI spillover, and multiple Java client/server technologies. The proposed AI extension can add no-show risk prediction while preserving explainability, auditability, and database-enforced safety.
