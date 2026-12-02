# Study Room Reservation System

An individual COMP 371 course project: a Java 21 console application for discovering study rooms, checking time-slot availability, booking and managing reservations, and checking in. MongoDB stores rooms and reservations; an application-facing repository interface keeps the domain and tests independent of the database driver.

**Project repository (main):** https://github.com/Frayplayer/COMP-371-Project/tree/main

**Author:** Christopher Youssef — **Student number:** 300197431

> **Course spec note:** the attachment/pasted specification was not present in the repository or this session's Library when implementation began. This project follows the concrete scope relayed with the assignment (Java 21, Maven, MongoDB/repository abstraction, design patterns, tests, checkpoint templates, and documentation). Reconcile any additional course-specific rubric details before submission.

## Requirements and features

The four user-facing capabilities are:

1. Browse rooms and find available rooms for a requested interval.
2. Reserve an available room.
3. View and cancel reservations associated with the entered student ID.
4. Check in to a reservation during its check-in window.

Business rules: reservation start must be in the future; end must follow start; duration is at most four hours; a student may have at most three active reservations; overlapping active bookings for a room are rejected. Check-in is permitted from 15 minutes before until 15 minutes after the scheduled start. A checked-in reservation cannot be cancelled. The console uses a student ID as a lightweight identity label; this is a course-project prototype, not an authentication system.

## Prerequisites

- JDK 21 (verify with `java -version`)
- Apache Maven 3.9+ (verify with `mvn -version`)
- MongoDB Community Server 7.0+ running locally, or a MongoDB-compatible deployment reachable from the machine

## Configure MongoDB safely

By default the application connects to `mongodb://localhost:27017` and uses database `study_room_reservation`. Override with environment variables; never commit credentials or connection strings:

PowerShell:

```powershell
$env:MONGODB_URI = "mongodb://localhost:27017"
$env:MONGODB_DATABASE = "study_room_reservation"
mvn exec:java
```

For a local MongoDB installation, the URI above is the default and the override is optional. For MongoDB Atlas, configure `MONGODB_URI` from your own secret manager or local environment; the value is intentionally not supplied here. Never commit credentials or paste a credential-bearing URI into command history, screenshots, or this README. Database access is needed to start the interactive application; unit tests use an in-memory repository and do not require MongoDB.

The repository idempotently seeds three sample rooms (`R101`, `R202`, `R303`) when the application starts. The project creates the `rooms` and `reservations` collections as needed.

## Build, test, and run

From the repository root:

```powershell
mvn clean test
mvn package
mvn exec:java
```

At startup enter a student ID. Times use the machine's local time zone and the format `yyyy-MM-dd HH:mm`. The application persists all reservations in MongoDB. Maven downloads declared dependencies on first use.

## Project layout

```text
src/main/java/edu/comp371/studyroom/
  Main.java                         Console interface and composition root
  application/                      Use-case service and reservation policy strategy
  domain/                           Room, Reservation, and lifecycle state objects
  repository/                       Repository contract and MongoDB implementation
src/test/java/                      JUnit 5 application/service tests (no MongoDB required)
docs/
  checkpoints/                      Official-structure CP1, CP2, and CP3 stages (Markdown and PDF)
  diagrams/                          Mermaid sources and rendered SVG diagrams
  documentation.pdf                 Consolidated final documentation
  PROJECT-DOCUMENTATION.md          Requirements, use cases, UML, architecture, decisions, traceability
  CONTRIBUTION-DECLARATION.md/.pdf  Editable final contribution declaration and review copy
```

## Design and verification

The Repository abstraction isolates persistence. `StandardReservationPolicy` is a Strategy for variable booking rules, and the reservation lifecycle is modeled with the State pattern (`RESERVED`, `CHECKED_IN`, `CANCELLED`, `COMPLETED`). See the [rendered reservation state model](docs/diagrams/reservation-state.svg), its [editable Mermaid source](docs/diagrams/reservation-state.mmd), and the [project documentation](docs/PROJECT-DOCUMENTATION.md) for model details and requirement-to-test traceability.

Checked-in reservations are marked `COMPLETED` at or after their scheduled end the next time a relevant service operation loads them. This is a deterministic lazy transition; no background scheduler is required, and reservations that were not checked in remain uncompleted.

The consolidated [documentation PDF](docs/documentation.pdf) embeds the Reservation State Model in Section 7 (page 6).

## Demonstration

[Watch the Project Demo](https://ufv1974-my.sharepoint.com/:v:/g/personal/christopher_youssef_student_ufv_ca/IQCaURaPBHoTTLOTZLnuZv2QATZZQjopk9_OB-Fp-FKH6F4?e=VnBeJo)

The [final contribution declaration](docs/CONTRIBUTION-DECLARATION.md) is a separate editable draft with a PDF export. Review the contribution summary, then complete the declaration fields yourself.

The video is linked externally and is not included in the repository. Do not include private MongoDB credentials in submitted files.
