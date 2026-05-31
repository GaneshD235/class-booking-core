# API Demo — curl Commands

All endpoints follow the happy path in order. Each step depends on the ID returned from the previous step.

---

## Step 1 — Create a Course

```bash
curl -X POST http://localhost:8080/api/v1/teacher/courses \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Python Coding",
    "description": "Learn Python from scratch"
  }'
```

**Expected:** `201 Created` — copy the `id` from the response.

---

## Step 2 — Create an Offering

```bash
curl -X POST http://localhost:8080/api/v1/teacher/offerings \
  -H "Content-Type: application/json" \
  -d '{
    "courseId": 1,
    "teacherId": "teacher-001",
    "title": "Saturday Batch",
    "description": "Weekend batch for beginners",
    "timeZone": "Asia/Kolkata"
  }'
```

**Expected:** `201 Created` — copy the offering `id` from the response.

---

## Step 3 — Add Sessions to the Offering

Run all three commands. Times are entered in the teacher's timezone (`Asia/Kolkata`).

**Session 1:**
```bash
curl -X POST http://localhost:8080/api/v1/teacher/offerings/1/sessions \
  -H "Content-Type: application/json" \
  -d '{
    "startTime": "2025-06-07T18:00:00",
    "endTime": "2025-06-07T19:00:00"
  }'
```

**Session 2:**
```bash
curl -X POST http://localhost:8080/api/v1/teacher/offerings/1/sessions \
  -H "Content-Type: application/json" \
  -d '{
    "startTime": "2025-06-14T18:00:00",
    "endTime": "2025-06-14T19:00:00"
  }'
```

**Session 3:**
```bash
curl -X POST http://localhost:8080/api/v1/teacher/offerings/1/sessions \
  -H "Content-Type: application/json" \
  -d '{
    "startTime": "2025-06-21T18:00:00",
    "endTime": "2025-06-21T19:00:00"
  }'
```

**Expected:** `201 Created` for each session.

---

## Step 4 — Get Teacher Offerings

```bash
curl -X GET "http://localhost:8080/api/v1/teacher/offerings?teacherId=teacher-001"
```

**Expected:** `200 OK` — all 3 sessions shown in `Asia/Kolkata` time (`18:00:00`).

---

## Step 5 — Browse Offerings as Parent (Timezone Conversion)

```bash
curl -X GET "http://localhost:8080/api/v1/parent/offerings?parentTimeZone=America/New_York"
```

**Expected:** `200 OK` — same sessions now show `08:30:00` (New York EDT, UTC-4).  
This confirms UTC storage and per-viewer timezone conversion is working.

---

## Step 6 — Book an Offering

```bash
curl -X POST http://localhost:8080/api/v1/parent/offerings/1/book \
  -H "Content-Type: application/json" \
  -d '{
    "parentId": "parent-001",
    "parentTimeZone": "America/New_York"
  }'
```

**Expected:** `201 Created` — booking with `status: CONFIRMED` and session times in New York timezone.

---

## Step 7 — Duplicate Booking (should fail)

Same parent tries to book the same offering again.

```bash
curl -X POST http://localhost:8080/api/v1/parent/offerings/1/book \
  -H "Content-Type: application/json" \
  -d '{
    "parentId": "parent-001",
    "parentTimeZone": "America/New_York"
  }'
```

**Expected:** `409 Conflict` — `"You have already booked this offering."`

---

## Step 8 — Time Conflict Detection (should fail)

First, create a second offering with an overlapping session.

**Create offering:**
```bash
curl -X POST http://localhost:8080/api/v1/teacher/offerings \
  -H "Content-Type: application/json" \
  -d '{
    "courseId": 1,
    "teacherId": "teacher-001",
    "title": "Roblox Game Design",
    "description": "Learn game design",
    "timeZone": "Asia/Kolkata"
  }'
```

**Add overlapping session** (June 14, 18:30–19:30 IST overlaps with already booked June 14, 18:00–19:00 IST):
```bash
curl -X POST http://localhost:8080/api/v1/teacher/offerings/2/sessions \
  -H "Content-Type: application/json" \
  -d '{
    "startTime": "2025-06-14T18:30:00",
    "endTime": "2025-06-14T19:30:00"
  }'
```

**Try to book it as the same parent:**
```bash
curl -X POST http://localhost:8080/api/v1/parent/offerings/2/book \
  -H "Content-Type: application/json" \
  -d '{
    "parentId": "parent-001",
    "parentTimeZone": "America/New_York"
  }'
```

**Expected:** `409 Conflict` — `"One or more sessions in this offering conflict with your existing bookings."`

---

## Step 9 — Get Parent Bookings

```bash
curl -X GET "http://localhost:8080/api/v1/parent/bookings?parentId=parent-001&parentTimeZone=America/New_York"
```

**Expected:** `200 OK` — list of confirmed bookings with session times in New York timezone.

---

## Booking Rules Verified

| Rule | Step | Expected Result |
|---|---|---|
| Booking at offering level | Step 6 | All 3 sessions booked together |
| Duplicate booking rejected | Step 7 | 409 Conflict |
| Time conflict rejected | Step 8 | 409 Conflict |
| Timezone conversion | Step 5 | IST 18:00 → EDT 08:30 |
