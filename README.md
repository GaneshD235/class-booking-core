# Global Class Offering Booking System

A production-ready backend service for a global live-learning platform where teachers conduct online classes for students across different countries and timezones.

---

## Project Overview

Teachers create courses and schedule offerings (batches) with multiple sessions. Parents browse available offerings and book them. The system handles timezone conversion automatically — teachers enter session times in their local timezone, and parents always see times in their own timezone.

**Key capabilities:**
- Teachers create courses, offerings, and sessions
- Session times stored in UTC and converted per viewer's timezone
- Parents book entire offerings (not individual sessions)
- Prevents duplicate bookings and time conflicts across sessions
- Handles concurrent booking attempts safely via pessimistic locking

---

## Architecture

```
src/main/java/com/undooschool/booking/
├── controller/          # REST layer
│   ├── TeacherController.java
│   └── ParentController.java
├── service/             # Business logic
│   ├── OfferingService.java
│   └── BookingService.java
├── repository/          # Spring Data JPA
│   ├── CourseRepository.java
│   ├── OfferingRepository.java
│   ├── SessionRepository.java
│   └── BookingRepository.java
├── model/               # JPA entities
│   ├── Course.java
│   ├── Offering.java
│   ├── Session.java
│   ├── Booking.java
│   └── Status.java
├── dto/
│   ├── request/
│   └── response/
├── exception/           # Global error handling
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   └── BookingConflictException.java
├── payload/response/
│   ├── ServiceResponse.java
│   ├── Error.java
│   └── PaginatedResult.java
├── common/
│   ├── BookingConstants.java
│   ├── BookingMessage.java
│   └── TimeZoneUtils.java
└── config/
    └── OpenApiConfig.java
```

**Timezone flow:**
```
Teacher input (local time) → toUtcInstant() → stored as UTC Instant
UTC Instant → toZonedString(viewerTimezone) → shown to viewer in their local time
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.3.5 |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| Validation | Jakarta Bean Validation |
| API Docs | SpringDoc OpenAPI (Swagger UI) |
| Build Tool | Gradle 8.8 |
| Boilerplate | Lombok |
| Code Format | Spotless + Google Java Format |

---

## Database Schema

### courses
| Column | Type | Constraints |
|---|---|---|
| id | BIGSERIAL | PRIMARY KEY |
| name | VARCHAR | NOT NULL |
| description | VARCHAR | |
| created_at | TIMESTAMPTZ | auto-set on insert |

### offerings
| Column | Type | Constraints |
|---|---|---|
| id | BIGSERIAL | PRIMARY KEY |
| course_id | BIGINT | FK → courses(id), NOT NULL |
| teacher_id | VARCHAR | NOT NULL |
| title | VARCHAR | NOT NULL |
| description | VARCHAR | |
| time_zone | VARCHAR | NOT NULL (e.g. `Asia/Kolkata`) |
| created_at | TIMESTAMPTZ | auto-set on insert |

### sessions
| Column | Type | Constraints |
|---|---|---|
| id | BIGSERIAL | PRIMARY KEY |
| offering_id | BIGINT | FK → offerings(id), NOT NULL |
| teacher_id | VARCHAR | NOT NULL |
| start_time | TIMESTAMPTZ | NOT NULL, stored in UTC |
| end_time | TIMESTAMPTZ | NOT NULL, stored in UTC |
| created_at | TIMESTAMPTZ | auto-set on insert |

### bookings
| Column | Type | Constraints |
|---|---|---|
| id | BIGSERIAL | PRIMARY KEY |
| parent_id | VARCHAR | NOT NULL |
| offering_id | BIGINT | FK → offerings(id), NOT NULL |
| status | VARCHAR | NOT NULL (`CONFIRMED`, `CANCELLED`) |
| booked_at | TIMESTAMPTZ | auto-set on insert |

**Unique constraint on bookings:** `(parent_id, offering_id)` — prevents a parent from booking the same offering twice.

---

## Timezone Handling

All session times are stored in **UTC** in the database regardless of where the teacher is located. Conversion happens at two points:

**On write (teacher adds a session):**
```
Teacher's LocalDateTime + Offering timezone → converted to UTC Instant → saved to DB
```

**On read (anyone views sessions):**
```
UTC Instant from DB + viewer's timezone → formatted String → returned in response
```

This means:
- A teacher in `Asia/Kolkata` entering `18:00` stores `12:30 UTC`
- A parent in `America/New_York` (EDT, UTC-4) sees `08:30`
- A parent in `Europe/London` (BST, UTC+1) sees `13:30`

The conversion is handled by `TimeZoneUtils` in the `common/` package using Java's `ZoneId` and `DateTimeFormatter`.

---

## Concurrency Handling

Two concurrent booking scenarios are handled:

**Scenario 1 — Two parents booking the same offering simultaneously:**
The unique constraint on `(parent_id, offering_id)` in the `bookings` table ensures only one booking per parent per offering at the database level. If two requests race, one succeeds and the other gets a constraint violation which is caught and returned as a `409 Conflict`.

**Scenario 2 — One parent sending simultaneous overlapping booking requests:**
Before running the conflict check, `BookingService.bookOffering()` acquires a **pessimistic write lock** on the parent's existing booking rows:

```
findByParentIdForUpdate(parentId)  ← acquires PESSIMISTIC_WRITE lock
  → existsByParentIdAndOffering_Id(...)  ← duplicate check
  → existsConflict(...)  ← overlap check
  → save(booking)  ← commit
```

This forces concurrent requests for the same parent to execute serially — the second request waits until the first transaction commits before proceeding. Once it proceeds, it sees the newly committed booking and correctly rejects the conflicting request.

---

## Running Locally

### Prerequisites
- Java 17+
- PostgreSQL 14+ running locally
- Gradle (or use the included `./gradlew` wrapper)

### 1. Clone the repository
```bash
git clone https://github.com/GaneshD235/global-class-booking-service.git
cd global-class-booking-service
```

### 2. Set up the database
```sql
CREATE DATABASE undooschool_booking;
CREATE USER booking_user WITH PASSWORD 'booking_pass';
GRANT ALL PRIVILEGES ON DATABASE undooschool_booking TO booking_user;
```

### 3. Run the application
```bash
./gradlew bootRun
```

Hibernate will auto-create all tables on first run. The app starts on `http://localhost:8080`.

### 4. Access Swagger UI
```
http://localhost:8080/swagger-ui.html
```

---

## Running with Docker

### Prerequisites
- Docker
- Docker Compose

### Start everything with one command
```bash
docker-compose up --build
```

This starts both the application and a PostgreSQL container. The app will be available at `http://localhost:8080`.

### Stop
```bash
docker-compose down
```

To also delete the database volume:
```bash
docker-compose down -v
```
