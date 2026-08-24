# Smart Laboratory Resource Allocation

This repository implements the **DFW-GPR** research prototype: Dynamic Fairness-Weighted allocation with Grace-Period Reclamation. It compares the proposed allocation strategy with FCFS and static-priority baselines, prevents concurrent double bookings, and supports spillover to another laboratory through Java RMI.

## Architecture

| Module | Responsibility |
| --- | --- |
| `smartlab-core` | Domain model, allocation scoring, weighted interval scheduling, FCFS/static-priority baselines, fairness metrics |
| `smartlab-api` | Spring Boot REST API, Hibernate persistence, PostgreSQL migrations, allocation experiments, waitlist and reclamation |
| `smartlab-federation` | RMI contract, two-node demonstration, timeout/circuit-breaker spillover client |
| `smartlab-legacy-web` | API-backed walk-in servlet, read-only JDBC report, JSP and EJB demonstration |
| `smartlab-desktop` | JavaFX/FXML technician occupancy and check-in/out console |

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) and [docs/IMPLEMENTATION_PLAN.md](docs/IMPLEMENTATION_PLAN.md) before adding features.

## Prerequisites

- Java 22 is installed in this environment.
- Docker Desktop is installed for PostgreSQL.
- Maven does **not** need a global installation: the committed Maven Wrapper downloads it automatically.

## Run locally

```powershell
cd main
docker compose up -d postgres
.\mvnw.cmd clean verify
.\mvnw.cmd -pl smartlab-api spring-boot:run
```

Or start the containerized API and database together with `docker compose up --build`. Docker Desktop must be running first.

The API starts at `http://localhost:8080`. The health endpoint is `GET /actuator/health`.

## Foundation API

- `POST /api/auth/register` creates a student account with a BCrypt password; elevated roles are seeded/admin-provisioned only.
- `POST /api/auth/login` returns short-lived access and rotating refresh tokens; `POST /api/auth/refresh` rotates a refresh token and `POST /api/auth/logout` revokes it. Seed accounts are `student`, `faculty`, `technician`, and `admin` at `@smartlab.local`, each with password `password`.
- `/api/labs` and `/api/resources` support authenticated reads and admin-only create/update/delete operations.
- `POST /api/booking-requests` saves a request as `PENDING`.
- `POST /api/booking-requests/{id}/confirm` is admin-only and confirms through a per-resource lock, transactional overlap query, and PostgreSQL exclusion constraint. Every successful confirmation writes an audit record.
- `POST /api/allocation/batch` applies `FCFS`, `STATIC_PRIORITY`, or `DFW-GPR` to the pending queue; `POST /api/allocation/experiments` runs the three policies on one fixed-seed workload and persists replay records.
- `GET /api/technician/occupancy` plus technician check-in/out endpoints drive the JavaFX console. Missed check-ins expire after the grace period and produce a finite waitlist offer.
- `GET /api/resources/compatible?startsAt=...&endsAt=...` returns resources compatible with the authenticated user's certifications and without a maintenance window. Admin endpoints under `/api/certifications` manage certification assignment and requirements.
- `POST /api/waitlist/{bookingId}/accept` accepts an active waitlist offer; `GET /api/waitlist/notifications` reads the user's recovery notifications.
- Swagger is available at `/swagger-ui.html`.

See [docs/PROJECT_IMPLEMENTATION_GUIDE.md](docs/PROJECT_IMPLEMENTATION_GUIDE.md) for the complete research basis, exact code paths, lifecycle, delivery status, and evaluation procedure.
