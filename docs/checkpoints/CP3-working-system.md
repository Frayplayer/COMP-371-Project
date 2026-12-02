# COMP 371 Checkpoint 3 — Working System and Integration Review

## Project Identification

| Item | Information |
|---|---|
| Project title | Study Room Reservation System |
| Work mode | Individual |
| Student | Christopher Youssef — 300197431 |
| Git URL | https://github.com/Frayplayer/COMP-371-Project/tree/main |
| Date | December 2, 2026 |

This is the integrated implementation stage of the same project documentation begun in CP1 and refined in CP2. The separate final contribution declaration is provided in `docs/CONTRIBUTION-DECLARATION.md`; it is not part of CP3.

## Feature Completion Status

| ID | Feature | Status | Evidence / limitation |
|---|---|---|---|
| F1 | Browse rooms and room details. | Complete in code | Console calls the service; MongoDB adapter seeds three default rooms. Live DB output is unverified. |
| F2 | Find rooms available for an interval. | Complete | Strict active-reservation overlap query; service tests cover availability and cancellation release. |
| F3 | Create a reservation. | Complete | Service, policy, and repository flow; tests cover success, overlap, duration, and active limit. |
| F4 | View reservations for entered student ID. | Complete in code | Service/repository query by student ID; a live database walkthrough is unverified. |
| F5 | Cancel an eligible owned reservation. | Complete | Ownership/state checks and persistence path; tests cover cancellation and ownership rejection. |
| F6 | Check in during the allowed window and complete attended reservations after their scheduled end. | Complete | State transitions and inclusive check-in window; tests cover check-in and scheduled completion boundaries. Completion is lazy on relevant service operations, not a background task. |
| F7 | Seed and persist room/reservation data with MongoDB. | Implemented; live readiness unverified | MongoDB adapter, collections, indexes, seed, and environment configuration exist; no live smoke test or persistence-across-restarts confirmation. |

## Current Architecture and Changes Since CP2

The architecture remains as designed in CP2: `Main` is the console/composition root, `StudyRoomService` coordinates use cases, `ReservationPolicy` and `ReservationState` isolate policy/lifecycle behavior, and `StudyRoomRepository` separates application logic from MongoDB. No architectural change was required after integration; the principal CP2-to-CP3 change is that the planned service and MongoDB adapter now exist and automated service behavior is verified.

![Current package architecture](../diagrams/package-architecture.svg)

The class diagram is available as [design-class-diagram.svg](../diagrams/design-class-diagram.svg); the booking interaction is shown in [booking-sequence.svg](../diagrams/booking-sequence.svg).

## Design Patterns Actually Implemented

- **Repository:** `StudyRoomRepository` is the application-facing contract; `MongoStudyRoomRepository` implements MongoDB persistence. Tests use an in-memory implementation.
- **Strategy:** `ReservationPolicy` is injected into `StudyRoomService`; `StandardReservationPolicy` validates future intervals, the four-hour duration maximum, and the three-active-reservation limit.
- **State:** `Reservation` delegates lifecycle status and transitions to state objects from `ReservationStates`; checked-in reservations become completed at or after their scheduled end.

These match CP2's candidate-pattern reasoning. No pattern change was needed. Completion is evaluated and persisted on the first subsequent service operation that loads a due checked-in reservation; the system does not run a background scheduler.

## Reservation State Model

The lifecycle model below matches `ReservationStates`: new reservations enter `RESERVED`, then may be cancelled or checked in. Check-in is allowed inclusively from 15 minutes before to 15 minutes after the scheduled start. Only checked-in reservations transition to `COMPLETED`, at or after the scheduled end, when a relevant service operation next loads them. Reserved bookings are not completed automatically; cancelled and completed reservations reject further lifecycle actions.

![Implemented reservation state model](../diagrams/reservation-state.svg)

Editable source: [reservation-state.mmd](../diagrams/reservation-state.mmd).

## MongoDB Persistence Readiness

| Readiness check | Status | Evidence |
|---|---|---|
| MongoDB repository contract and adapter implemented | [x] | `StudyRoomRepository`, `MongoStudyRoomRepository`. |
| URI/database are environment-configurable | [x] | `MONGODB_URI`, `MONGODB_DATABASE`; no credentials are committed. |
| Room and reservation collections/mapping defined | [x] | Adapter maps `rooms` and `reservations`; room seed upserts R101, R202, R303. |
| Queries/indexes for student and room intervals defined | [x] | Student index and room/start/end index; active overlap query uses strict interval bounds. |
| Live MongoDB connection smoke test completed | [ ] | Not run: MongoDB service was unavailable and `localhost:27017` was unreachable in the verification environment. |
| Create, close, restart, and reload persistence verified | [ ] | Not verified; do not infer durability from the adapter implementation alone. |

**Data represented for persistence**

- `rooms`: room ID, name, capacity, and feature list.
- `reservations`: reservation ID, student ID label, room ID, start/end timestamps, and status.

The adapter implements these mappings, but actual persisted records and persistence across application restarts have not been observed in a live database.

## Automated Test Status

`mvn clean test package` succeeds with thirteen JUnit service tests (0 failures, 0 errors, 0 skipped). The tests use an in-memory repository and run without MongoDB.

| Meaningful behavior | Test evidence |
|---|---|
| Reserving a room creates a `RESERVED` booking and makes the interval unavailable. | `createsReservationAndMakesRoomUnavailable` |
| Overlapping active reservations are rejected. | `rejectsOverlappingReservation` |
| Booking longer than four hours is rejected. | `rejectsReservationLongerThanFourHours` |
| Cancelling releases the room interval. | `cancellationReleasesTimeSlot` |
| Ownership is checked before cancellation. | `rejectsCancellationByAnotherStudent` |
| Check-in window and state change are enforced. | `acceptsCheckInAtStartOfCheckInWindow`, `rejectsCheckInOutsideWindow` |
| Checked-in reservations complete only at/after their end; reserved reservations do not. Repeated reads are safe. | `checkedInRemainsActiveBeforeEnd`, `checkedInCompletesAtEnd`, `checkedInCompletesAfterEndIdempotently`, `reservedRemainsReservedAfterEnd` |
| A due completion is saved before the active-reservation limit is evaluated for a new booking. | `dueCheckInCompletesBeforeActiveLimit` |
| Three-active-reservation limit is enforced. | `enforcesThreeActiveReservationsPerStudent` |

## Build and Integration Readiness

- Java 21 is the configured compiler release; verification in this environment used Java 22 and Maven 3.9.9.
- `mvn clean test package` passes; tests do not require a live MongoDB instance.
- `mvn exec:java` is the documented interactive launch command and requires reachable MongoDB at startup.
- MongoDB connection and cross-restart persistence remain unverified; this is the principal integration readiness gap.
- Configuration uses environment variables and the repository contains no committed MongoDB credentials.

## Traceability Sample

| Feature / requirement | Use case and design/UML | Implementation | Test / evidence |
|---|---|---|---|
| F2 / FR-2: find available rooms without active overlap. | UC-1 reservation availability check; [booking sequence](../diagrams/booking-sequence.svg); strict interval rule. | `StudyRoomService.findAvailableRooms`; `MongoStudyRoomRepository.findOverlappingReservations`. | `createsReservationAndMakesRoomUnavailable`; `cancellationReleasesTimeSlot`. |
| F3 / FR-3: reserve only when rules pass. | UC-1; [booking activity](../diagrams/booking-activity.svg); `ReservationPolicy` Strategy and reservation lifecycle. | `StudyRoomService.reserve`; `StandardReservationPolicy`; `StudyRoomRepository.saveReservation`. | `rejectsReservationLongerThanFourHours`; `rejectsOverlappingReservation`; `enforcesThreeActiveReservationsPerStudent`. |
| F5/F6 / FR-5/FR-6/FR-7: cancel, check in in-window, and complete checked-in reservations at/after end. | [Reservation state model](../diagrams/reservation-state.svg); `ReservationState` State pattern. | `Reservation.cancel` / `Reservation.checkIn` / `Reservation.complete`; `StudyRoomService.completeIfDue`. | `cancellationReleasesTimeSlot`; `acceptsCheckInAtStartOfCheckInWindow`; `checkedInRemainsActiveBeforeEnd`; `checkedInCompletesAtEnd`; `checkedInCompletesAfterEndIdempotently`; `dueCheckInCompletesBeforeActiveLimit`; `reservedRemainsReservedAfterEnd`. |

## Remaining Issues (Ranked)

1. **High — Live MongoDB integration evidence:** connect to a configured local/Atlas service, create and reload a reservation, and record the result. Not yet verified in this environment.
2. **Medium — Concurrency:** current read/check/save flow does not prevent simultaneous conflicting requests.
3. **Low — Prototype identity:** student ID is a label, not authentication; this is explicitly outside the project scope.
4. **Low — Video content verification:** a Project Demo video link is provided in the README; this project update did not review the video contents.

## Final-Week Plan

1. When a MongoDB service is available, run the documented console workflow and verify a reservation can be read after restarting the application.
2. Re-run `mvn clean test package` and confirm the submission ZIP contains current docs, diagrams, editable stages, and final PDFs.
3. If a demonstration is required, record the room browse, availability, reservation, cancellation, and check-in paths using non-secret configuration.

## Demonstration Readiness

The console workflows and automated service tests are ready for a walkthrough. The README links to the Project Demo video. A live demonstration of MongoDB-backed persistence and persistence across restarts remain unverified and require a reachable database.

## Questions for Instructor


## Instructor Review

**Feedback:**

**Required changes:**

**Date:**
