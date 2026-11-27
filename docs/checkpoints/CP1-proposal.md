# Checkpoint 1 — Proposal

Study Room Reservation System
Christopher Youssef
300197431
COMP 371 section
https://github.com/Frayplayer/COMP-371-Project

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

## Schedule / checkpoint plan

- Agree on scope, proposed use cases, technology, and risks.
- Finalize requirements, UML, architecture, repository contract, and design-pattern rationale.
- Demonstrate integrated behavior, tests, setup readiness, known limitations, and contribution declaration.
