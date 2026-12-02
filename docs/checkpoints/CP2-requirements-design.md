# Study Room Reservation System — CP2: Requirements and Design Refinement

**Author:** Christopher Youssef

**Student number:** 300197431

**Repository:** https://github.com/Frayplayer/COMP-371-Project

**Stage:** CP2 — refinement of the CP1 baseline

> **Carry-forward instruction:** CP2 is the second stage of the same final documentation set. Keep the CP1 problem, user scope, and design intent as the baseline; refine them into requirements and design evidence below. CP3 carries these requirements, models, and decisions into implementation status, verification, limitations, and the final contribution declaration. This file is an editable stage snapshot, not an extra report.

## CP1 baseline carried forward

The problem remains finding and reserving suitable study rooms without booking conflicts. The four proposed capabilities remain room discovery/availability, reservation creation, viewing/cancellation, and check-in. The selected direction remains Java 21, Maven, MongoDB through `StudyRoomRepository`, and a console UI. CP2 makes the initial rule assumptions testable and documents the system structure that CP3 will verify.

## Requirements baseline and acceptance evidence

| ID | Requirement refined from CP1 | Acceptance evidence carried into CP3 |
|---|---|---|
| FR-1 | List known rooms with ID, name, capacity, and features. | Console room listing and `Room` model. |
| FR-2 | Find rooms with no active overlapping reservation for a proposed interval. | Availability use case; overlap/cancellation tests. |
| FR-3 | Create a reservation for an existing room when time, student-limit, and availability rules pass. | Service/policy checks and booking tests. |
| FR-4 | View reservations associated with the entered student ID and cancel an eligible owned reservation. | List/cancel use cases; lifecycle and ownership checks. |
| FR-5 | Check in to an owned reservation within 15 minutes before or after its scheduled start. | State-transition boundary tests. |
| NFR-1 | Persist room and reservation records in MongoDB through a repository abstraction. | `StudyRoomRepository` contract and MongoDB adapter; live check requires a configured database. |
| NFR-2 | Build with JDK 21/Maven and run deterministic unit tests without MongoDB. | Maven compiler release 21 and in-memory repository tests. |
| NFR-3 | Read MongoDB configuration from the process environment and commit no credentials. | README setup guidance and package review. |

### Rule refinements

- Start must be strictly after the current time; end must be strictly after start.
- A reservation may last no more than four hours.
- A student may hold at most three active (`RESERVED` or `CHECKED_IN`) reservations.
- Same-room active reservations overlap when `existing.start < requested.end` and `existing.end > requested.start`; adjacent slots are allowed.
- Check-in is accepted inclusively from 15 minutes before through 15 minutes after start.
- Only `RESERVED` reservations can be cancelled or checked in. Student ID is not authentication.

## Use cases carried into the design

1. **Browse / availability:** select a future interval and see rooms with no active overlap.
2. **Reserve:** select an existing room and interval; validate booking policy and conflict rules, then persist a `RESERVED` booking.
3. **Manage reservation:** view bookings for the entered student ID or cancel an owned reservation in a cancellable state.
4. **Check in:** check in to an owned reservation during the inclusive 15-minute window.

## Architecture and design decisions

Detailed package and class diagrams, booking sequence, lifecycle model, and design decision record are maintained in the final consolidated document, especially sections 5–10. They are the authoritative design baseline for CP3; keep this stage synchronized if the design changes.

- **Repository:** `StudyRoomRepository` gives the application a storage-independent query/save boundary; `MongoStudyRoomRepository` owns MongoDB documents, indexes, and room seeding.
- **Strategy:** `ReservationPolicy` and `StandardReservationPolicy` isolate replaceable booking rules from use-case orchestration.
- **State:** `ReservationState` implementations govern legal reservation lifecycle operations instead of distributing transition checks across the console.
- **Console:** chosen for a compact individual project focused on domain behavior and persistence.

## CP2 status and handoff into CP3

The refined baseline is reflected in the current implementation and test suite: room listing/search, booking, reservation listing/cancellation, and check-in are implemented; service tests exercise booking, conflict rejection, policy limits, ownership, cancellation, and check-in boundaries. MongoDB persistence is implemented, but live integration remains a CP3 readiness item because it requires a reachable MongoDB instance.

**Changes from CP1:** the four capabilities and technology remain; assumptions were made precise as FR/NFR acceptance requirements and the rule boundaries above. No feature scope was added.

**CP3 carries forward:** this requirements table, use cases, architecture and pattern choices, plus any deviations and evidence, into the final integrated documentation.
