# COMP 371 Checkpoint 2 — Requirements, Design, and Architecture Review

## Project Identification

| Item | Information |
|---|---|
| Project title | Study Room Reservation System |
| Work mode | Individual |
| Student | Christopher Youssef — 300197431 |
| Git URL | https://github.com/Frayplayer/COMP-371-Project/tree/main |
| Date | December 2, 2026 |
| Clone/build status | Repository is available in the project workspace. `mvn clean test package` passes; eight service tests pass. |

Final contribution documentation is maintained separately from CP3 in `docs/CONTRIBUTION-DECLARATION.md` and its PDF export.

## What Changed Since CP1

CP1's study-room availability problem, individual console-project scope, and Java/Maven/MongoDB direction remain unchanged. The four initially proposed booking capabilities are refined below into seven feature identifiers, explicit business rules, two end-to-end use cases, and design evidence. The 15-minute inclusive check-in window is now specified. The repository and MongoDB adapter are implemented, but a live database connection has not been verified.

## Current Feature List

| ID | Feature | Priority | Status at CP2 |
|---|---|---|---|
| F1 | Browse rooms and room details. | Core | Implemented in console/service; MongoDB-backed catalog code is present. |
| F2 | Find rooms available for an interval. | Core | Implemented; active interval conflicts are checked. |
| F3 | Create a reservation. | Core | Implemented with time, student-limit, and room-conflict validation. |
| F4 | View reservations for the entered student ID. | Core | Implemented. |
| F5 | Cancel an eligible owned reservation. | Core | Implemented with ownership and lifecycle checks. |
| F6 | Check in during the allowed window and complete attended reservations after their scheduled end. | Core | Implemented; completion is persisted on the next relevant service operation, without a background scheduler. |
| F7 | Seed and persist room/reservation data with MongoDB. | Supporting | MongoDB adapter and configuration implemented; live service connection remains unverified. |

## Requirements and Use Cases

### Requirements carried forward

| ID | Requirement |
|---|---|
| FR-1 | List known rooms with ID, name, capacity, and features. |
| FR-2 | Find rooms with no active overlapping reservation for a proposed interval. |
| FR-3 | Create a reservation for an existing room if time, student-limit, and availability rules pass. |
| FR-4 | List reservations associated with the entered student ID. |
| FR-5 | Cancel an owned reservation when its state permits cancellation. |
| FR-6 | Check in to an owned reservation only during the check-in window. |
| FR-7 | Complete a checked-in reservation at or after its scheduled end on the next service operation that loads it; never auto-complete an unchecked-in reservation. |
| NFR-1 | Build with Java 21/Maven and run deterministic unit tests without MongoDB. |
| NFR-2 | Persist room/reservation data through a repository abstraction; read MongoDB settings from environment variables and commit no credentials. |

### Business rules refined from CP1

- Start must be strictly after the current time; end must be strictly after start.
- Maximum reservation duration is four hours.
- A student may hold at most three active (`RESERVED` or `CHECKED_IN`) reservations.
- Same-room active bookings overlap when `existing.start < requested.end` and `existing.end > requested.start`; adjacent bookings are allowed.
- Check-in is permitted inclusively from 15 minutes before to 15 minutes after the scheduled start.
- Only a `RESERVED` booking may be cancelled or checked in. The entered student ID is a label, not authentication.

### Use Case UC-1 — Reserve an available room

**Primary actor:** Student

**Preconditions:** The application is running; a room and future interval are supplied; MongoDB must be reachable for interactive persistence.

**Main success flow**

1. Student chooses the reserve option and selects a room and start/end time.
2. Console passes the entered student ID, room ID, and interval to `StudyRoomService`.
3. Service confirms the room exists, loads the student's reservations, and asks `ReservationPolicy` to validate the interval and active-booking limit.
4. Service checks for active reservations overlapping the same room and interval.
5. With all checks passed, service creates a `RESERVED` reservation and asks the repository to save it.
6. Console displays the reservation ID, room, interval, and status.

**Alternatives and failures**

- Unknown room: service rejects the request; no reservation is saved.
- Invalid/non-future interval, duration over four hours, or active-booking limit reached: policy rejects the request.
- Active overlap: request is rejected; adjacent intervals remain valid.
- MongoDB unavailable: interactive startup or persistence fails explicitly; no successful persistence is claimed.

### Use Case UC-2 — Cancel an owned reservation

**Primary actor:** Student

**Preconditions:** A reservation exists; the student has its ID; the entered student ID is used as the ownership label.

**Main success flow**

1. Student selects the cancel option and enters a reservation ID.
2. `StudyRoomService` loads the reservation and verifies its stored student ID matches the entered ID.
3. The reservation's current state permits cancellation.
4. The service changes the reservation to `CANCELLED` and asks the repository to save it.
5. Console displays the updated status; the cancelled interval no longer blocks availability.

**Alternatives and failures**

- Missing reservation or mismatched student ID: the action is rejected and no update is saved.
- The reservation is already checked in or otherwise in a non-cancellable state: explicitly rejected.
- Database unavailable during the operation: persistence is not reported as successful.

Room listing, availability search, viewing reservations, and check-in remain separate supported features; their behavior and acceptance tests are summarized in the feature and traceability sections.

## Domain Model

`Room` stores room identity, name, capacity, and features. `Reservation` stores reservation/student/room IDs, start/end instants, and lifecycle status. `ReservationState` controls allowed lifecycle actions. `ReservationPolicy` owns booking-time and student-limit rules. Student is an entered identity label, not a separately authenticated account.

![Study room reservation domain model](../diagrams/domain-model.svg)

Editable source: [domain-model.mmd](../diagrams/domain-model.mmd).

## Current Dynamic UML

### Reservation sequence

![Reservation creation sequence](../diagrams/booking-sequence.svg)

Editable source: [booking-sequence.mmd](../diagrams/booking-sequence.mmd).

### Reservation activity

![Reservation activity workflow](../diagrams/booking-activity.svg)

Editable source: [booking-activity.mmd](../diagrams/booking-activity.mmd).

### Reservation state lifecycle

The lifecycle includes the implemented `CHECKED_IN`-to-`COMPLETED` transition at or after the scheduled end. The service evaluates and persists it on a later relevant operation; reservations that were not checked in are never auto-completed.

![Implemented reservation state model](../diagrams/reservation-state.svg)

Editable source: [reservation-state.mmd](../diagrams/reservation-state.mmd).

## Proposed Architecture and Package View

The console entry point (`edu.comp371.studyroom.Main`) handles user input and wires dependencies. `application` contains `StudyRoomService` and booking policy. `domain` contains room/reservation models and state behavior. `repository` contains the storage contract and MongoDB adapter. Tests use an in-memory implementation of the repository contract.

![Package architecture](../diagrams/package-architecture.svg)

Editable source: [package-architecture.mmd](../diagrams/package-architecture.mmd).

## Repository Boundary

- **Persisted room fields:** room ID (`_id`), name, capacity, and features. The adapter upserts three default rooms (`R101`, `R202`, `R303`) when initialized.
- **Persisted reservation fields:** reservation ID (`_id`), student ID label, room ID, start/end dates, and status.
- **Abstraction:** `StudyRoomRepository` exposes room/reservation queries and reservation saving without MongoDB types in the application contract.
- **MongoDB implementation:** `MongoStudyRoomRepository` maps collections/documents, seeds rooms, creates query indexes, and performs active-overlap searches.
- **Connection status:** environment variables are implemented (`MONGODB_URI`, `MONGODB_DATABASE`); live connection and persistence across restarts are not verified in the available environment.

## Candidate Design Patterns (Provisional Reasoning)

These were proposed in CP1 and now appear in the implementation; CP3 will record them as actually implemented and note any differences.

- **Repository:** isolates MongoDB document/query details from application behavior and permits an in-memory test double.
- **Strategy:** `ReservationPolicy` makes booking rules a replaceable policy rather than embedding them in console or persistence code.
- **State:** `ReservationState` delegates cancellation/check-in behavior to the reservation's current lifecycle state.

## Implementation Progress

- Java 21-targeted Maven project and console composition root are present.
- F1–F6 are implemented in service/console workflows; thirteen JUnit service tests cover distinct success and rejection behavior, including the scheduled completion transition added during implementation.
- `StudyRoomRepository` and the MongoDB adapter implement F7, including seed data, serialization, indexes, and environment-based connection settings.
- Tests use an in-memory repository and do not require a live MongoDB instance.
- Integration limitation: no live MongoDB connection/smoke test is available, so persistence across restarts is not claimed.

## Main Feedback Request

Please review whether the requirements/use cases and selected console/MongoDB architecture are sufficiently scoped for the individual project, and whether the explicit live-database verification limitation needs additional course-specific evidence.

## Questions for Instructor


## Before Submitting

- [x] CP1 scope is carried forward and changes are stated.
- [x] Requirements, two detailed use cases, domain model, dynamic UML, architecture, repository boundary, and provisional pattern rationale are documented.
- [x] MongoDB verification status is distinguished from implementation status.
- [ ] Resolve any instructor feedback recorded below.

## Instructor Review

**Feedback:**

**Required changes:**

**Date:**
