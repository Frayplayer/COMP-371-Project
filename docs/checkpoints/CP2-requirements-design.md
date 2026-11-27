# Checkpoint 2 — Requirements, Design, and Architecture

> Editable checkpoint template. Replace every `[FILL IN: ...]` item with actual course information or review outcomes.

## Project and review information

- **Student:** [FILL IN: full name]
- **Student ID / section:** [FILL IN]
- **Review date:** [FILL IN]
- **Instructor / reviewer:** [FILL IN]
- **Repository URL:** https://github.com/Frayplayer/COMP-371-Project

## Requirements baseline

| ID | Requirement | Acceptance evidence |
|---|---|---|
| FR-1 | List known rooms and their capacity/features. | Console room listing; Room model. |
| FR-2 | Find rooms with no active overlapping reservation for a proposed interval. | Availability use case and overlap tests. |
| FR-3 | Create a reservation for an existing room when the student and time-slot rules pass. | Service and persistence tests. |
| FR-4 | View a student's reservations and cancel an eligible reservation. | Console use cases and lifecycle tests. |
| FR-5 | Check in to an owned reservation within 15 minutes of its start. | State-transition tests. |
| NFR-1 | Persist room and reservation records in MongoDB through a repository abstraction. | `StudyRoomRepository`, MongoDB adapter, config docs. |
| NFR-2 | Build with JDK 21 and Maven; execute deterministic tests without MongoDB. | `pom.xml`, JUnit service tests. |
| NFR-3 | Keep credentials out of tracked files and document environment-based setup. | README configuration guidance. |

## Use cases

1. **Browse / availability:** student selects a future interval and sees rooms without overlapping active reservations.
2. **Reserve:** student selects a room and interval; system verifies policy and conflicts, then stores a `RESERVED` record.
3. **Manage reservation:** student lists their bookings or cancels a reservation while its state allows cancellation.
4. **Check in:** student checks in during the inclusive 15-minute window around the scheduled start; state becomes `CHECKED_IN`.

## Design pattern and repository rationale

- **Repository:** `StudyRoomRepository` expresses room/reservation queries and saves in application terms; `MongoStudyRoomRepository` owns MongoDB documents, indexes, and seed records. This isolates driver concerns and allows tests to supply a memory implementation.
- **Strategy:** `ReservationPolicy` defines the booking-rule boundary; `StandardReservationPolicy` implements the current future-time, duration, and per-student active-booking rules. A changed policy can be supplied without rewriting orchestration.
- **State:** `ReservationState` implementations govern legal cancellation/check-in transitions for the reservation lifecycle. Invalid transitions are rejected by the current state object rather than scattered UI conditionals.

## UML / architecture baseline

Use the maintained diagrams in [Project Documentation](../PROJECT-DOCUMENTATION.md): package/architecture view, class diagram, booking sequence, and reservation lifecycle. Keep those diagrams synchronized with any implementation changes made after this checkpoint.

## Integration plan and status

- Domain and policy tests: [FILL IN: planned/completed and evidence]
- MongoDB adapter / persistence: [FILL IN: planned/completed and environment]
- Console workflows: [FILL IN: planned/completed]
- Integration risks or rubric adjustments: [FILL IN]
- Instructor feedback and agreed changes: [FILL IN]
