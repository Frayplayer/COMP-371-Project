# Checkpoint 3 — Working System and Readiness Review

> Editable final checkpoint template. Replace every `[FILL IN: ...]` item with verified evidence and personal/course details. Do not invent a demo URL or contribution attribution.

## Project and submission details

- **Project:** Study Room Reservation System
- **Student / ID:** [FILL IN: full name / student ID]
- **Course / section:** [FILL IN]
- **Instructor:** [FILL IN]
- **Submission date:** [FILL IN]
- **Repository URL:** https://github.com/Frayplayer/COMP-371-Project
- **Demo video URL:** [FILL IN: URL, or write "Not provided"]

## Implemented system

The delivered application has four user-facing capabilities: browse and search availability, reserve a room, view/cancel reservations, and check in. MongoDB persists rooms and reservation lifecycle state. Booking policy enforces future starts, a maximum four-hour duration, at most three active reservations per student, and rejection of overlapping active bookings. Check-in is accepted within the 15-minute window around start.

## Verification record

Fill in from the actual submission environment:

| Check | Command / evidence | Result |
|---|---|---|
| JDK version | `java -version` | [FILL IN] |
| Maven version | `mvn -version` | [FILL IN] |
| Automated tests | `mvn clean test` | [FILL IN: pass count / failure details] |
| Package build | `mvn package` | [FILL IN] |
| MongoDB interactive smoke test | [FILL IN: environment and observed result] | [FILL IN] |

Tests use a memory repository; live persistence must be separately verified against a configured MongoDB server.

## Setup and operational readiness

Follow the repository-root README. Configure `MONGODB_URI` and optionally `MONGODB_DATABASE` in the process environment; do not place secrets in the repository.

- **MongoDB mode:** [FILL IN: local MongoDB or Atlas]
- **Local MongoDB URI:** [FILL IN: local URI, or "Not used"]
- **Atlas connection:** [FILL IN: configured securely; never include credentials or the URI]

The command-line date/time parser uses the local timezone. Known limitations: student IDs are not authenticated, room records are sample seed data, and this prototype does not implement administrator operations, notifications, or booking edits.

## Design, requirements, and traceability

Review the architecture, UML, decision record, and requirement-to-test mapping in [Project Documentation](../PROJECT-DOCUMENTATION.md). Record any final deviations from the CP2 baseline here: [FILL IN].

## Individual contribution declaration

> I, **[FILL IN: full name]**, completed this project individually. The work I personally completed includes **[FILL IN: specific design, implementation, tests, and documentation contributions]**. Any external resources or assistance permitted by course policy are disclosed here: **[FILL IN: citations/assistance, or "None"]**. I confirm this declaration is accurate and follows the course academic-integrity requirements.

**Signature / date:** [FILL IN]

## Final reflection

- Most important design decision and reason: [FILL IN]
- Most useful test / defect found: [FILL IN]
- Remaining limitation or next improvement: [FILL IN]
