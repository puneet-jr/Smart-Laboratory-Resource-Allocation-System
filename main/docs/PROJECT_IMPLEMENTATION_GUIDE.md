# SmartLab DFW-GPR: Implementation and Research Guide

## Core idea

SmartLab allocates scarce university-lab resources. It is not a CRUD-only scheduler: a request enters as `PENDING`, an allocation policy chooses a non-overlapping set, PostgreSQL proves the final interval is safe, technicians record attendance, and an unattended reservation can be re-offered to the waitlist after a bounded grace period.

The prototype compares identical fixed-seed workloads with three policies:

| Policy | Meaning |
| --- | --- |
| `FCFS` | Arrival-order baseline. |
| `STATIC_PRIORITY` | Fixed priority-weight baseline. |
| `DFW-GPR` | Dynamic Fairness-Weighted allocation with Grace-Period Reclamation, plus optional RMI sibling-lab spillover. |

DFW-GPR calculates `priorityWeight + fairnessBonus + equipmentFitBonus - conflictPenalty`. The fairness bonus is `fairnessWeight * (1 - requesterRecentUsage / maximumRecentUsage)`. The resulting configurable weights are experiment inputs, not claimed to be universally optimal.

## Previous research and this contribution

1. **Weighted interval scheduling** is established dynamic programming. SmartLab’s per-resource maximum-value non-overlap selection is an application of it, not a claim of invention. See [Dynamic Algorithms for Interval Scheduling on a Single Machine](https://arxiv.org/abs/1412.8005).
2. **Jain’s fairness index** is used to measure distribution of accepted requester-minutes. It originates in Jain, Chiu and Hawe’s [DEC-TR-301A](https://www.cs.wustl.edu/~jain/papers/ftp/fairness.pdf).
3. **No-show scheduling** has substantial appointment-scheduling literature. [Zacharias and Pinedo (2014)](https://doi.org/10.1111/poms.12065) examine appointments with no-shows and overbooking. SmartLab differs by never overbooking: it expires only unchecked reservations, then sends one finite waitlist offer while retaining the database no-overlap invariant.
4. **Bearer token transport** follows the `Authorization: Bearer` model described in [RFC 6750](https://www.rfc-editor.org/info/rfc6750/); HTTPS and a non-default secret are mandatory outside development.

The new, bounded contribution is the evaluated combination of dynamic usage fairness, interval selection, grace-period reclamation, replayable workload experiments, database-backed overlap correctness, and local-first RMI spillover in the university laboratory setting. It must not be presented as a claim that each ingredient is novel.

## Architecture and exact code paths

| Capability | Exact implementation path |
| --- | --- |
| Core data model | `smartlab-core/src/main/java/com/smartlab/core/domain` |
| Policy/configuration | `smartlab-core/src/main/java/com/smartlab/core/algorithm/AllocationPolicy.java`, `AllocationStrategies.java` |
| DFW scoring | `smartlab-core/src/main/java/com/smartlab/core/algorithm/AllocationScorer.java`, `DfwGprAllocationStrategy.java` |
| FCFS/static baselines | `smartlab-core/src/main/java/com/smartlab/core/algorithm/FcfsAllocationStrategy.java`, `StaticPriorityAllocationStrategy.java` |
| Weighted selection | `smartlab-core/src/main/java/com/smartlab/core/algorithm/WeightedIntervalAllocationStrategy.java` |
| Fairness measure | `smartlab-core/src/main/java/com/smartlab/core/metrics/FairnessMetrics.java` |
| Reproducible simulation | `smartlab-core/src/main/java/com/smartlab/core/simulation` |
| Authentication/RBAC | `smartlab-api/src/main/java/com/smartlab/api/security` |
| Request creation/catalog | `smartlab-api/src/main/java/com/smartlab/api/api/FoundationService.java`, `BookingRequestController.java` |
| Correct confirmation | `smartlab-api/src/main/java/com/smartlab/api/api/concurrent` |
| Batch allocation and experiments | `smartlab-api/src/main/java/com/smartlab/api/api/allocation` |
| Technician/check-in/waitlist lifecycle | `smartlab-api/src/main/java/com/smartlab/api/api/lifecycle` |
| Persistent state | `smartlab-api/src/main/java/com/smartlab/api/domain` and `repository` |
| Database migrations | `smartlab-api/src/main/resources/db/migration/V5__concurrency_safe_confirmation.sql`, `V6__allocation_reclamation_and_waitlist.sql` |
| Federation | `smartlab-federation/src/main/java/com/smartlab/federation` |
| JavaFX client | `smartlab-desktop/src/main/java/com/smartlab/desktop`, `src/main/resources/technician-console.fxml` |
| Servlet/JSP/EJB client | `smartlab-legacy-web/src/main/java/com/smartlab/legacy`, `src/main/webapp` |
| 200-user evaluation | `docs/jmeter/200-client-confirmation.jmx` |

## End-to-end working

1. An authenticated user calls `POST /api/booking-requests`; `FoundationService` stores `PENDING`.
2. An administrator calls `POST /api/allocation/batch` with `FCFS`, `STATIC_PRIORITY`, or `DFW-GPR`. `AllocationBatchService` maps current queue data to the core model and calls the selected strategy.
3. Selected items are confirmed only through `BookingConfirmationService`: a fair per-resource JVM lock reduces local races, a transaction locks database rows, and PostgreSQL exclusion constraints reject active overlap across all API instances. Successful actions create a decision audit.
4. Rejected/conflicting queue requests become `WAITLISTED`, with a durable priority/time entry. `POST /api/allocation/experiments` uses `SyntheticWorkloadGenerator` and `ExperimentRunner` to run all policies on one seed and stores seed, workload, policy, and result JSON in `allocation_runs`.
5. The JavaFX technician client calls `GET /api/technician/occupancy`, check-in/out, maintenance, and return-to-service endpoints. `UsageLog` data becomes the dynamic fairness input for later allocations.
6. `BookingLifecycleService.reclaimExpiredBookings` executes on schedule. It changes late unchecked `CONFIRMED` bookings to `EXPIRED`, saves a notification, and offers one overlapping waitlist request for `SMARTLAB_WAITLIST_OFFER_MINUTES`. Acceptance reuses the same confirmation pipeline.
7. `RmiSpilloverClient` tries configured sibling RMI nodes with a bounded timeout. It returns local-only fallback after failures and opens a short circuit breaker; `VirtualRmiLabCluster` provides two demonstration nodes.

## What this completion adds

- Configurable DFW-GPR weights and one strategy factory shared by production batch allocation and experiments.
- Deterministic synthetic workloads with acceptance, rejection, utilization, average wait, allocation latency, and Jain fairness results.
- Persistent replay records in `allocation_runs`.
- Persistent waitlist, notifications, grace-period expiry, finite offers, and technician check-in/out.
- Active overlap protection for both `CONFIRMED` and `CHECKED_IN` states.
- RMI two-node demonstration, timeout retries, circuit breaker, and local fallback.
- Connected JavaFX technician console with occupancy, check-in/out, maintenance, and return-to-service flows.
- Legacy portal writes through the Spring API rather than direct JDBC; its JDBC servlet is now reporting-only and the EJB counts the operational booking table.
- A JMeter 200-client scenario and its execution guide.

## Run and evaluate

```powershell
cd main
docker compose up -d postgres
.\mvnw.cmd test
.\mvnw.cmd -pl smartlab-api spring-boot:run
```

Use PostgreSQL, not H2, to validate the exclusion constraint. Run reproducible figures through `POST /api/allocation/experiments` and retain `GET /api/allocation/runs`; only compare results using the same seed and workload specification. See [`jmeter/README.md`](jmeter/README.md) for the concurrency run.

## Prototype boundaries

- RMI virtual-node reservations are in-memory demonstration adapters; a real sibling lab needs durable reservation storage.
- Notifications are persisted in-app; email/SMS delivery is intentionally outside this prototype.
- The JavaFX client holds a supplied JWT only in memory and must use HTTPS in deployment.
- Refresh tokens are stored as SHA-256 hashes and rotate on use; certification and maintenance eligibility is enforced on request creation and revalidated at confirmation. Token/certification administration should still be protected by HTTPS, secret rotation, and production operational controls.
