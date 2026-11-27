# Checkpoint 1 — Proposal

> Editable proposal template for the Study Room Reservation System. Replace every `[FILL IN: ...]` item before submission. Do not claim features that are not present in the final build.

## Project and author

- **Project title:** Study Room Reservation System
- **Student name:** [FILL IN: full name]
- **Student ID:** [FILL IN: student ID]
- **Course / section:** [FILL IN: COMP 371 section]
- **Instructor:** [FILL IN: instructor]
- **Date / term:** [FILL IN: date and term]
- **Repository URL:** https://github.com/Frayplayer/COMP-371-Project

## Problem and motivation

Students need a reliable way to discover suitable study rooms and avoid arriving to find a room occupied. A reservation workflow should expose room availability, reject conflicting bookings, and make reservation lifecycle rules visible.

## Proposed solution

Build an individual Java 21 console application backed by MongoDB. A student supplies a student ID, lists rooms, searches availability for a time interval, creates a reservation, views or cancels their bookings, and checks in close to the reservation start.

## Scope and success criteria

The four capabilities are room discovery/availability, booking, reservation viewing/cancellation, and check-in. The system will enforce future start times, positive durations no longer than four hours, no overlapping active bookings per room, a three-active-reservation limit per student, and a 15-minute check-in window.

Success means the project builds with Maven, its automated tests cover at least three distinct observable behaviors without requiring MongoDB, and an operator can run the console with a separately configured MongoDB instance.

## Proposed technology and design

- Java 21; Maven; JUnit 5.
- MongoDB persistence accessed only through `StudyRoomRepository`.
- Repository abstraction for persistence; Strategy pattern for booking policy; State pattern for reservation lifecycle.
- Console UI to keep the project focused on core modeling and rules.

## Risks and assumptions

- MongoDB must be available for interactive use; tests use an in-memory repository.
- Student ID is a label, not a credential. Authentication, payments, admin room management, and notifications are out of scope.
- Times are interpreted in the host machine's local time zone by the CLI and stored as instants.
- [FILL IN: additional course-specific requirement/risk, if applicable]

## Schedule / checkpoint plan

- **CP1:** agree on scope, proposed use cases, technology, and risks.
- **CP2:** finalize requirements, UML, architecture, repository contract, and design-pattern rationale.
- **CP3:** demonstrate integrated behavior, tests, setup readiness, known limitations, and contribution declaration.

## Approval / feedback

- **Instructor feedback:** [FILL IN]
- **Changes agreed:** [FILL IN]
