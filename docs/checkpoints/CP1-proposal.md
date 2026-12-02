# Study Room Reservation System — CP1: Proposal Baseline

**Author:** Christopher Youssef

**Student number:** 300197431

**Repository:** https://github.com/Frayplayer/COMP-371-Project

**Stage:** CP1 — initial scope and proposal baseline

> **Carry-forward instruction:** CP1 is the opening stage of the final project document, not a separate report. CP2 refines this problem, scope, assumptions, and design direction into requirements and architecture; CP3 records the integrated implementation and final readiness. Preserve the CP1 baseline as context and record material refinements in the later stages.

## Problem and motivation

Students need a reliable way to discover suitable study rooms and avoid arriving to find a room occupied. A reservation workflow should expose room availability, reject conflicting bookings, and make reservation lifecycle rules visible.

## Proposed solution and intended users

Build an individual Java 21 console application backed by MongoDB. A student supplies a student ID as an identity label, lists rooms, searches availability for a time interval, creates a reservation, views or cancels their bookings, and checks in close to the reservation start. This prototype does not authenticate student IDs.

## Initial scope

The proposal groups the intended experience into four user-facing capabilities:

1. Browse rooms and find availability for a proposed interval.
2. Reserve an available room.
3. View and cancel reservations associated with the entered student ID.
4. Check in to a reservation near its scheduled start.

Initial rule assumptions are future start, positive duration no longer than four hours, no overlapping active reservations per room, a maximum of three active reservations per student, and a 15-minute check-in window on either side of start. CP2 turns these assumptions into explicit acceptance requirements and validates them against the design.

## Proposed technology and design direction

- Java 21 and Maven; JUnit 5 for automated tests.
- MongoDB persistence accessed only through a `StudyRoomRepository` abstraction.
- Repository abstraction for persistence, Strategy for the booking policy, and State for reservation lifecycle transitions.
- Console UI to focus the individual-project scope on domain rules, persistence, and testable workflows.

## Initial success criteria

- Build and run using the documented Java/Maven setup.
- Exercise the core workflows through a clear console interface.
- Cover at least three distinct behaviors with automated tests that do not require MongoDB.
- Run interactive persistence against a separately configured MongoDB instance.

## Initial assumptions and boundaries

- MongoDB is available for interactive use; unit tests use an in-memory repository.
- Student ID is a label, not a credential.
- Times are entered in the host machine's local time zone and stored as instants.
- Authentication, payments, administrative room management, notifications, and booking edits are outside the proposed scope.

## CP1 handoff into CP2

**Baseline carried forward:** the four capabilities, proposed stack, repository boundary, Strategy/State design direction, and rule assumptions above.

**Refinement expected in CP2:** assign requirement IDs and acceptance evidence; detail use cases, domain/class relationships, repository responsibilities, architecture, pattern rationale, and integration status. If implementation evidence changes a proposal assumption, record the change rather than silently replacing the baseline.
