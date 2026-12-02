# COMP 371 Checkpoint 1 — Scope and Project Proposal

## Project Identification

| Item | Information |
|---|---|
| Project title | Study Room Reservation System |
| Work mode | Individual |
| Student | Christopher Youssef — 300197431 |
| Git URL | https://github.com/Frayplayer/COMP-371-Project/tree/main |
| Date | December 2, 2026 |

## Scope Expectations

This proposal establishes the problem, users, feature scope, business-rule assumptions, and project boundaries. CP2 carries this scope forward into requirements, use cases, UML, architecture, and design decisions. CP3 reports implementation and integration status against that same baseline. The checkpoints are stages of the final project documentation, not separate projects.

## Problem Statement

University students often need quiet, suitable spaces for individual or group study, but they may not know which rooms are available or whether a room will remain free for their intended period. Without a shared reservation record, students can arrive at occupied rooms or create conflicting expectations about who may use a space. This project proposes a small console-based Study Room Reservation System that lists a seeded room catalogue, checks room availability for a time interval, creates reservations, lets a student review or cancel reservations associated with an entered student ID, and permits check-in near booking start. The system uses Java 21 and MongoDB through a repository boundary, with booking policy and lifecycle rules handled in the application and domain. It is an individual course prototype; student IDs are labels, not authenticated identities.

## Intended Users and Candidate Actors

- **Primary user / actor:** a student browsing rooms and managing reservations using a student ID label.
- **Supporting system actor:** MongoDB, which stores the room catalogue and reservation records.
- **Out of scope:** authenticated identity provider, room administrator, and external notification service.

## Proposed Features

| ID | Priority | Description |
|---|---|---|
| F1 | Core | Browse rooms and their IDs, names, capacities, and features. |
| F2 | Core | Find rooms with no active booking overlapping a requested future time interval. |
| F3 | Core | Create a reservation for an existing room when booking rules and availability permit it. |
| F4 | Core | View reservations associated with the entered student ID. |
| F5 | Core | Cancel an eligible reservation owned by the entered student ID. |
| F6 | Core | Check in to a reservation during the defined check-in window. |
| F7 | Supporting | Seed a small room catalogue and persist room/reservation data through MongoDB. |

## Initial Business Rules

| ID | Initial assumption |
|---|---|
| BR-1 | A reservation must start in the future and end after its start. |
| BR-2 | A reservation may last no more than four hours. |
| BR-3 | A student may hold at most three active reservations. |
| BR-4 | Active reservations for one room cannot overlap; adjacent time intervals are allowed. |

The check-in window is expected to be near the reservation start and is made precise during CP2. Student IDs are input labels only; they do not prove identity.

## Scope Boundaries

**In scope:** room listing and availability search, reservation creation, viewing and cancellation, check-in, business-rule validation, MongoDB persistence behind a repository interface, and automated service tests.

**Out of scope:** authentication, authorization beyond matching the entered student ID, administrator functions, dynamic room management, payments, notifications, booking edits, and a web/mobile interface.

## Initial Risks and Uncertainties

- MongoDB availability and connection configuration may affect interactive use; the service tests should remain runnable without MongoDB.
- The availability-check-then-save flow may allow simultaneous requests to race; transactional protection is not part of this initial scope.
- Times are entered in the host's local timezone and persisted as instants; timezone expectations should be clear to users.
- Course-specific rubric details beyond the requirements available to the project may need confirmation.

## Questions for Instructor


## Before Submitting

- [x] Project title, individual work mode, student details, and repository URL are recorded.
- [x] Problem statement is within the requested 100–150 word range.
- [x] Feature scope and initial business rules are identified.
- [x] In-scope and out-of-scope work is stated.
- [ ] Confirm any additional rubric-specific expectations not captured here.

## Instructor Review

**Feedback:**

**Required changes:**

**Date:**
