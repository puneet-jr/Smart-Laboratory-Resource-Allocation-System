# System Architecture

## Research mechanism

DFW-GPR assigns each compatible request an allocation value:

```text
score = priorityWeight + fairnessBonus + equipmentFit - conflictPenalty
fairnessBonus = 30 * (1 - requesterRecentUsage / maximumRecentUsage)
```

Requests are partitioned by resource and selected using weighted interval scheduling. A confirmed booking that is not checked in by `start + gracePeriod` becomes `EXPIRED`; the resource is re-offered to the waitlist in the next implementation phase. Requests that cannot be locally served can be sent to a sibling RMI node with a federation-distance penalty.

The score formula and all policy weights are configuration inputs to an experiment. Do not claim they are universally optimal: evaluate them against FCFS and static priority under the same deterministic workload.

## Components

```mermaid
flowchart LR
  Client[Student / Faculty client] --> API[Spring Boot API]
  API --> Engine[DFW-GPR allocation engine]
  API --> DB[(PostgreSQL + Hibernate)]
  API --> RMI[RMI federation client]
  RMI --> Node[Sibling lab node]
  Desktop[JavaFX technician console] --> API
  Kiosk[Servlet/JSP walk-in portal] --> JDBC[Raw JDBC reporting / registration]
  JDBC --> DB
  API --> Scheduler[Grace-period reclamation scheduler]
```

## Booking correctness model

1. The API takes a JVM `ReentrantLock` keyed by resource ID to avoid needless local races.
2. It locks overlapping booking rows in the current transaction.
3. PostgreSQL's `EXCLUDE USING gist` constraint is the cross-process final authority: it rejects overlapping `CONFIRMED` or `CHECKED_IN` intervals even if multiple API instances run.
4. Hibernate's `@Version` protects updates to an existing booking such as check-in and cancellation.

The lock is an optimization; correctness must never depend on an in-memory lock because a production deployment can have several API instances.

## Data model

`users` owns role and authentication data. `resources` belongs to a lab and carries capacity, certifications, and maintenance restrictions. `bookings` holds a time range, status, grace period, score, and optimistic-lock version. `allocation_audit_events` records the policy inputs and decision result required for deterministic replay. The first migration currently establishes the booking table and overlap guarantee; catalog/user migrations are the next core-domain step.

## Syllabus mapping

| Concept | Implementation location |
| --- | --- |
| Multithreading | Resource lock coordinator, `ExecutorService` workload runner, race-condition tests |
| JavaFX | `smartlab-desktop`, FXML technician occupancy, check-in/out, and maintenance console |
| Networking/RMI | `smartlab-federation` remote allocation contract/node |
| Servlet/JDBC | `smartlab-legacy-web` walk-in servlet and direct JDBC connection |
| JSP/EJB | JSP portal and a stateless EJB facade for deployment on a Jakarta EE server |
| Spring | REST API, scheduling, validation, configuration, security foundation |
| Hibernate | JPA entity mapping, `@Version`, repository queries |

## Boundary decisions

The API is the only writer for operational bookings. The legacy module submits requests through that API; its raw JDBC servlet is read-only reporting only. The JavaFX client calls the API rather than the database. The EJB class requires a Jakarta EE application server such as WildFly; embedded Spring Boot does not host EJBs.
