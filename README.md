# CourtBooking (Demo)

A small full-stack demo project: a tennis court booking system for clubs.

This project is intentionally scoped as an interview/demo MVP and shows:
- **Kotlin + Spring Boot** backend
- **REST API** for the Vue frontend
- **gRPC API** (same use cases, typed Protobuf contract) for service-to-service/CLI clients
- **PostgreSQL** persistence with Flyway migrations
- **Vue 3 + TypeScript + Vite + Tailwind CSS** frontend

## Project idea

Clubs can manage courts and let members book fixed 60-minute slots. The MVP focuses on the core booking flow and conflict-safe reservation logic.

### MVP features
- List courts
- Show availability per day (fixed hourly slots)
- Create a booking
- Cancel a booking
- List bookings for a selected date

### Business rule (important)
Double bookings are prevented at both levels:
- application check (friendly error)
- database constraint (race-condition safe, partial unique index for `CONFIRMED` bookings)

## Architecture

```text
.
├── proto/                  # Protobuf contract (single source of truth for gRPC)
├── backend/                # Kotlin/Spring Boot (REST + gRPC + JPA + Flyway)
│   └── src/main/kotlin/com/courtbooking/backend/
│       ├── domain/         # Domain models
│       ├── application/    # Use cases / business logic
│       └── adapters/
│           ├── web/        # REST controllers + DTOs + exception handling
│           ├── grpc/       # gRPC service adapter
│           └── persistence/ # JPA entities/repositories
├── frontend/               # Vue 3 + TypeScript + Vite + Tailwind
├── worker/                 # Small Kotlin gRPC client example
├── docker-compose.yml
└── .env.example
```

### Why both REST and gRPC?
- **REST** is a natural fit for the browser-based Vue frontend.
- **gRPC** exposes the same booking use cases via a typed contract (`proto/booking.proto`) for internal/service-to-service clients (see `worker/`).

Both adapters call the same application service (`BookingService`) to keep business logic in one place.

## Tech stack

- Backend: Kotlin, Spring Boot, Gradle, JPA/Hibernate, Flyway, grpc-spring-boot-starter
- Frontend: Vue 3, TypeScript, Vite, Tailwind CSS
- Database: PostgreSQL
- Contract: Protocol Buffers / gRPC

## Getting started

### Prerequisites
- Java 21+
- Node.js 20+
- Docker + Docker Compose (for Postgres / containerized run)

### 1) Start PostgreSQL

```bash
docker compose up -d db
```

The default connection settings match `.env.example`.

### 2) Run the backend

```bash
cd backend
./gradlew bootRun
```

Backend endpoints:
- REST: `http://localhost:8080`
- gRPC: `localhost:9090`

Health check:

```bash
curl http://localhost:8080/api/health
```

### 3) Run the frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend: `http://localhost:5173`

The frontend reads the API base URL from `VITE_API_BASE_URL` (defaults to `http://localhost:8080`).

## REST API (MVP)

- `GET /api/courts` - list active courts
- `GET /api/availability?date=YYYY-MM-DD` - availability slots for a day
- `GET /api/bookings?date=YYYY-MM-DD` - bookings for a day
- `POST /api/bookings` - create a booking
- `DELETE /api/bookings/{id}` - cancel a booking

Example:

```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "courtId": "11111111-1111-1111-1111-111111111111",
    "memberName": "Alex Meyer",
    "date": "2026-12-15",
    "startTime": "10:00:00"
  }'
```

## gRPC (demo)

The gRPC contract is defined in `proto/booking.proto` (`BookingService`).

A small example client is provided in `worker/`:

```bash
cd worker
./gradlew run
```

It calls `ListUpcomingBookings` via gRPC and prints the result.

## Run with Docker Compose

```bash
docker compose up --build
```

Services:
- Frontend: `http://localhost:5173`
- Backend REST: `http://localhost:8080`
- Backend gRPC: `localhost:9090`
- Postgres: `localhost:5432`

## Tests

Backend tests (uses H2 in test profile):

```bash
cd backend
./gradlew test
```

## Notes / next steps

This scaffold is meant to be extended. Good next steps for a production-ready version:
- Authentication/authorization (member vs. admin roles)
- Configurable opening hours and slot lengths
- Club/tenant support (SaaS/multi-tenant)
- Booking rules (max active bookings, cancellation window)
- Notifications/reminders (worker consuming gRPC or events)
- CI, linting/formatting, and integration tests with Testcontainers/Postgres
