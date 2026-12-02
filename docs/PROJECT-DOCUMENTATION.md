# Study Room Reservation System — Final Project Documentation

**Author:** Christopher Youssef

**Student number:** 300197431

**Course:** COMP 371

**Repository:** https://github.com/Frayplayer/COMP-371-Project

> This is the final consolidated documentation assembled and refined through CP1, CP2, and CP3. The checkpoint files are successive stages of this same work, not three unrelated supplementary reports. The course specification PDF itself was not available in the repository or session Library during implementation; verify any additional rubric-specific requirements before submission.

## Documentation progression: CP1 → CP2 → CP3

| Stage | Work established | How it is carried forward |
|---|---|---|
| **CP1 — Proposal baseline** | Problem, user goal, four-feature scope, proposed Java/Maven/MongoDB direction, repository/Strategy/State approach, and initial rule assumptions. | CP2 retains the problem and scope, turns the assumptions into identified acceptance requirements, and refines the design. |
| **CP2 — Requirements and design refinement** | FR/NFR baseline, rule boundaries, use cases, architecture and class relationships, repository responsibilities, pattern rationale, and integration status. | CP3 checks the same baseline against the implemented system and records verification, limitations, and any deviation. |
| **CP3 — Integrated final stage** | Feature implementation status, build/test evidence, MongoDB readiness caveat, traceability, remaining issues, and demonstration readiness. | This consolidated document brings the proposal, requirements, UML, design rationale, implementation evidence, and traceability together as the final documentation. The contribution declaration is a separate artifact. |

The editable stage snapshots are `docs/checkpoints/CP1-proposal.md`, `CP2-requirements-design.md`, and `CP3-working-system.md`; corresponding PDF exports sit beside them. The separate editable [contribution declaration](CONTRIBUTION-DECLARATION.md) and its PDF are provided for review and completion. Their progression is summarized above so the final PDF remains the authoritative whole-project account.

## 1. Purpose and scope

Students use the console application to browse study rooms, check availability for a time range, reserve a room, view or cancel their own reservations, and check in near a booking's start. A checked-in reservation becomes completed at or after its scheduled end when a relevant service operation next loads it. The system persists the sample room catalog and reservation records in MongoDB. Authentication, administrative room management, notifications, and booking edits are outside this individual-project scope.

### Functional requirements

| ID | Requirement |
|---|---|
| FR-1 | Display room ID, name, capacity, and features. |
| FR-2 | Return rooms with no active reservation overlapping a requested interval. |
| FR-3 | Reserve an existing room if the student policy and room-availability rules pass. |
| FR-4 | List the reservations associated with the entered student ID. |
| FR-5 | Cancel an owned reservation when its state allows cancellation. |
| FR-6 | Check in to an owned reservation only during the check-in window. |
| FR-7 | Transition a checked-in reservation to completed at or after its scheduled end when a service operation loads it; never auto-complete a reservation that was not checked in. |

### Non-functional requirements

| ID | Requirement |
|---|---|
| NFR-1 | Compile with Java 21 using Maven. |
| NFR-2 | Persist through MongoDB behind the `StudyRoomRepository` abstraction. |
| NFR-3 | Keep unit tests deterministic and runnable without a live MongoDB instance. |
| NFR-4 | Read MongoDB settings from environment variables and provide no committed credentials. |
| NFR-5 | Keep invalid booking and lifecycle operations explicit to the user. |

## 2. Business rules

1. Student ID is required, but is only a console identity label; there is no authentication.
2. Reservation start must be strictly after the current time; end must be strictly after start.
3. Reservation duration must not exceed four hours.
4. Each student may have at most three active reservations (`RESERVED` or `CHECKED_IN`).
5. Active reservations for the same room conflict when `existing.start < requested.end` and `existing.end > requested.start`; adjacent time slots do not overlap.
6. Check-in is permitted from 15 minutes before through 15 minutes after the scheduled start, inclusive.
7. Only a `RESERVED` reservation can be cancelled or checked in. Only a `CHECKED_IN` reservation can become `COMPLETED`, at or after its scheduled end; the status is persisted on the next service operation that loads that reservation. `CANCELLED` and `COMPLETED` are terminal.
8. The local console interprets entered times using the host's default timezone; MongoDB stores instants.

## 3. Use cases

| Use case | Primary actor | Main success | Key rejection |
|---|---|---|---|
| Browse rooms | Student | Lists seeded rooms and features. | Database unavailable at application start. |
| Find availability | Student | Lists rooms with no overlapping active reservation. | Invalid/non-future time interval. |
| Reserve a room | Student | Saves a new `RESERVED` booking. | Unknown room, overlap, invalid duration, or active-booking limit. |
| View reservations | Student | Displays bookings associated with the entered ID. | No matching reservations (empty result). |
| Cancel reservation | Student | Saves state as `CANCELLED`; slot becomes available. | Missing/foreign booking or invalid state. |
| Check in | Student | Saves state as `CHECKED_IN`. | Missing/foreign booking, invalid state, or outside check-in window. |

## 4. Domain model

- **Room** — stable room ID, display name, capacity, and feature list.
- **Reservation** — unique ID, student ID, room ID, start/end instants, and lifecycle state.
- **ReservationState** — state-specific operations that determine legal transitions.
- **ReservationPolicy** — a replaceable policy for time and student booking limits.

![Rendered domain model](diagrams/domain-model.svg)

Diagram source: [domain-model.mmd](diagrams/domain-model.mmd).

## 5. Design class diagram

![Rendered design class diagram](diagrams/design-class-diagram.svg)

Diagram source: [design-class-diagram.mmd](diagrams/design-class-diagram.mmd).

```mermaid
classDiagram
    class Main {
      +main(String[] args)
      -runMenu(Scanner, StudyRoomService)
    }
    class StudyRoomService {
      -StudyRoomRepository repository
      -ReservationPolicy policy
      -Clock clock
      +listRooms() List~Room~
      +findAvailableRooms(Instant, Instant) List~Room~
      +reserve(String, String, Instant, Instant) Reservation
      +reservationsFor(String) List~Reservation~
      +cancel(String, String) Reservation
      +checkIn(String, String) Reservation
    }
    class StudyRoomRepository {
      <<interface>>
      +findAllRooms() List~Room~
      +findRoomById(String) Optional~Room~
      +findReservationsByStudent(String) List~Reservation~
      +findReservationById(String) Optional~Reservation~
      +findOverlappingReservations(String, Instant, Instant) List~Reservation~
      +saveReservation(Reservation) void
    }
    class MongoStudyRoomRepository {
      -MongoCollection rooms
      -MongoCollection reservations
    }
    class ReservationPolicy {
      <<interface>>
      +validate(String, Instant, Instant, Instant, List~Reservation~) void
      +validateSlot(Instant, Instant, Instant) void
      +validateStudent(String, List~Reservation~) void
    }
    class StandardReservationPolicy
    class Room {
      +String id
      +String name
      +int capacity
      +List~String~ features
    }
    class Reservation {
      -String id
      -String studentId
      -String roomId
      -Instant start
      -Instant end
      -ReservationState state
      +cancel() void
      +checkIn(Instant) void
      +status() ReservationStatus
    }
    class ReservationState {
      <<interface>>
      +status() ReservationStatus
      +cancel() ReservationState
      +checkIn(Instant, Instant) ReservationState
    }
    class ReservedState
    class CheckedInState
    class CancelledState
    class CompletedState

    Main --> StudyRoomService
    StudyRoomService --> StudyRoomRepository
    StudyRoomService --> ReservationPolicy
    StudyRoomRepository <|.. MongoStudyRoomRepository
    ReservationPolicy <|.. StandardReservationPolicy
    StudyRoomService --> Room
    StudyRoomService --> Reservation
    Reservation --> ReservationState
    ReservationState <|.. ReservedState
    ReservationState <|.. CheckedInState
    ReservationState <|.. CancelledState
    ReservationState <|.. CompletedState
```

`ReservationStates` is a factory of the concrete state objects; the names in the diagram describe its private implementation classes.

## 6. Booking sequence

![Rendered booking sequence](diagrams/booking-sequence.svg)

Diagram source: [booking-sequence.mmd](diagrams/booking-sequence.mmd).

```mermaid
sequenceDiagram
    actor Student
    participant Console as Main / Console
    participant Service as StudyRoomService
    participant Policy as StandardReservationPolicy
    participant Repo as StudyRoomRepository
    participant Mongo as MongoDB
    Student->>Console: choose room and time interval
    Console->>Service: reserve(studentId, roomId, start, end)
    Service->>Repo: findRoomById(roomId)
    Repo->>Mongo: read room
    Mongo-->>Repo: room document
    Repo-->>Service: Room
    Service->>Repo: findReservationsByStudent(studentId)
    Repo->>Mongo: read student's reservations
    Mongo-->>Repo: reservation documents
    Repo-->>Service: reservations
    Service->>Policy: validate(student, time, reservations, now)
    Policy-->>Service: accepted or rule violation
    Service->>Repo: findOverlappingReservations(roomId, start, end)
    Repo->>Mongo: query active overlapping reservations
    Mongo-->>Repo: conflict results
    Repo-->>Service: no conflicts
    Service->>Repo: saveReservation(new reservation)
    Repo->>Mongo: upsert reservation document
    Mongo-->>Repo: persisted
    Repo-->>Service: saved
    Service-->>Console: RESERVED reservation
    Console-->>Student: show reservation ID and status
```

<!-- pdf-page-break -->

## 7. Reservation state model

![Rendered reservation lifecycle state diagram](diagrams/reservation-state.svg)

Diagram source: [reservation-state.mmd](diagrams/reservation-state.mmd).

```mermaid
stateDiagram-v2
    [*] --> RESERVED: successful reservation creation
    RESERVED --> CHECKED_IN: check in within inclusive 15-minute window
    RESERVED --> CANCELLED: cancel
    CHECKED_IN --> COMPLETED: service operation at or after scheduled end
    CANCELLED --> [*]
    COMPLETED --> [*]
```

The implemented state model has two transitions from `RESERVED`: cancel to `CANCELLED`, or check in to `CHECKED_IN` when `start - 15 minutes <= now <= start + 15 minutes`. A checked-in reservation becomes `COMPLETED` when `now >= end`. Completion is evaluated and persisted on the next service operation that loads the reservation (listing the student's reservations, making a new reservation, or attempting an owner action); no background scheduler is used. A reservation that was never checked in is not automatically completed. `CANCELLED` and `COMPLETED` reject further lifecycle actions.

## 8. Reservation activity workflow

![Rendered room reservation activity diagram](diagrams/booking-activity.svg)

Diagram source: [booking-activity.mmd](diagrams/booking-activity.mmd). This workflow covers the time-slot, room, student-limit, and room-conflict decisions before a reservation is saved.

## 9. Architecture and package view

![Rendered package architecture](diagrams/package-architecture.svg)

Diagram source: [package-architecture.mmd](diagrams/package-architecture.mmd).

```mermaid
flowchart LR
    subgraph presentation["edu.comp371.studyroom"]
      Main["Main (console UI / composition root)"]
    end
    subgraph application["application"]
      Service["StudyRoomService"]
      Policy["ReservationPolicy"]
      Standard["StandardReservationPolicy"]
    end
    subgraph domain["domain"]
      Room["Room"]
      Reservation["Reservation"]
      State["ReservationState / states"]
    end
    subgraph persistence["repository"]
      Contract["StudyRoomRepository"]
      MongoAdapter["MongoStudyRoomRepository"]
    end
    MongoDB[(MongoDB)]
    Main --> Service
    Service --> Policy
    Standard -. implements .-> Policy
    Service --> Contract
    Service --> Room
    Service --> Reservation
    Reservation --> State
    MongoAdapter -. implements .-> Contract
    MongoAdapter --> MongoDB
```

The application depends on repository and policy interfaces. Only the MongoDB adapter imports the driver; the test suite uses a small in-memory repository implementation of the same contract.

## 10. Design decision record

### DDR-1 — Use a console interface

- **Decision:** implement a line-oriented Java console rather than a web/mobile client.
- **Context:** the assignment scope emphasizes a complete individual system, domain rules, persistence, and design patterns; no existing UI direction was present in the repository.
- **Reason:** a console keeps implementation and setup small while exposing all core user workflows.
- **Trade-off:** no concurrent sessions, authentication, browser interface, or rich input validation.

### DDR-2 — Hide MongoDB behind a repository contract

- **Decision:** define `StudyRoomRepository` and provide `MongoStudyRoomRepository`.
- **Reason:** application behavior should not depend on MongoDB document/query APIs; tests can run against memory storage.
- **Trade-off:** the current adapter uses straightforward read/check/write operations; it does not provide transactional protection against simultaneous booking races.

### DDR-3 — Use Strategy for booking rules and State for lifecycle

- **Decision:** inject `ReservationPolicy` and model booking transitions with `ReservationState`.
- **Reason:** booking limits may change independently from the use-case service, while lifecycle transition validity belongs with the current reservation state.
- **Trade-off:** additional types vs. keeping rules centralized and transitions explicit.

## 11. Repository and MongoDB model

Database default: `study_room_reservation`. Collections:

- `rooms`: `_id`, `name`, `capacity`, `features`. The adapter upserts three sample rooms at initialization.
- `reservations`: `_id`, `studentId`, `roomId`, `start`, `end`, `status`. Indexes are created on `(roomId, start, end)` and `studentId`.

Configuration uses `MONGODB_URI` (default `mongodb://localhost:27017`) and `MONGODB_DATABASE` (default `study_room_reservation`). Do not check secrets into source control. For interactive use, MongoDB must be reachable at startup.

## 12. Requirement-to-design-to-test traceability

| Requirement | Design / implementation | Verification |
|---|---|---|
| FR-1 list rooms | `StudyRoomService.listRooms`, `MongoStudyRoomRepository.findAllRooms`, `Room` | CLI path; adapter can be smoke-tested against MongoDB. |
| FR-2 find available rooms | overlap predicate in repository; service filters rooms | `createsReservationAndMakesRoomUnavailable`, `cancellationReleasesTimeSlot`. |
| FR-3 booking rules and persistence | `StandardReservationPolicy`, `StudyRoomService.reserve`, repository save | `rejectsReservationLongerThanFourHours`, `rejectsOverlappingReservation`, `createsReservationAndMakesRoomUnavailable`. |
| FR-4 view/cancel own bookings | `reservationsFor`, ownership check, state cancellation | `cancellationReleasesTimeSlot`, `rejectsCancellationByAnotherStudent`. |
| FR-6 check-in | `StudyRoomService.checkIn`, `Reserved` state check-in window | `rejectsCheckInOutsideWindow`, `acceptsCheckInAtStartOfCheckInWindow`. |
| FR-7 scheduled completion | `ReservationStates.CheckedIn.complete`; `StudyRoomService.completeIfDue` evaluates and persists the transition on relevant service operations | `checkedInRemainsActiveBeforeEnd`, `checkedInCompletesAtEnd`, `checkedInCompletesAfterEndIdempotently`, `dueCheckInCompletesBeforeActiveLimit`, `reservedRemainsReservedAfterEnd`. |
| FR-3 student limit | `StandardReservationPolicy` counts active reservations | `enforcesThreeActiveReservationsPerStudent`. |
| NFR-1 Java 21/Maven | `pom.xml` compiler release 21 | `mvn clean test`, `mvn package`. |
| NFR-2 MongoDB repository | `StudyRoomRepository`, `MongoStudyRoomRepository` | Live MongoDB smoke test requires locally configured service. |
| NFR-3 no MongoDB needed by unit tests | test-only in-memory repository | JUnit tests run without database. |
| NFR-4 secret-safe configuration | environment variables, no default credentials | README setup review. |

## 13. Verification and known limitations

Final local verification used Java 22 and Maven 3.9.9; `pom.xml` targets Java release 21. `mvn clean test package` completed successfully with 13 tests, 0 failures, 0 errors, and 0 skipped. The automated tests use an in-memory repository and do not prove live MongoDB integration. A live interactive smoke test was not run: no `mongod` executable/service was available and `localhost:27017` was unreachable. For an interactive smoke test, configure a reachable local or Atlas MongoDB instance and run `mvn exec:java`.

Known limitations: student IDs are unauthenticated; seed room metadata is fixed in source; concurrency races between availability check and save are not prevented with a transaction or unique slot constraint; completion is evaluated lazily on relevant service operations rather than by a background scheduler; timezone behavior follows the local machine. These are explicit prototype boundaries rather than claims of production readiness.

## 14. Contribution declaration

The official-style contribution declaration is provided separately at [CONTRIBUTION-DECLARATION.md](CONTRIBUTION-DECLARATION.md) and `CONTRIBUTION-DECLARATION.pdf`. Its editable draft summarizes the project artifacts for the student's review; the student must confirm its accuracy and complete the declaration name/date fields.
