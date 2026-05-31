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

## Setup

### Prerequisites
- Java 17+
- PostgreSQL running locally
- Gradle (or use the included `gradlew` wrapper)

### Database Setup

Create the database and user in PostgreSQL:

```sql
CREATE DATABASE undooschool_booking;
CREATE USER booking_user WITH PASSWORD 'booking_pass';
GRANT ALL PRIVILEGES ON DATABASE undooschool_booking TO booking_user;
```

### Configuration

Default credentials are pre-configured in `application-local.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/undooschool_booking
    username: booking_user
    password: booking_pass
```

To override, set environment variables:
```
DB_URL=jdbc:postgresql://localhost:5432/undooschool_booking
DB_USERNAME=booking_user
DB_PASSWORD=booking_pass
```

### Running the Application

```bash
./gradlew bootRun
```

The app starts on `http://localhost:8080`.

Hibernate will auto-create all tables on first run (`ddl-auto: update`).

### API Documentation

Swagger UI is available at:
```
http://localhost:8080/swagger-ui.html
```
