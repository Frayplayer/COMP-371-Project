# Study Room Reservation System — CP3: Integrated Final Stage

**Author:** Chritopher Youssef

**Student number:** 300197431

**Repository:** https://github.com/Frayplayer/COMP-371-Project

**Stage:** CP3 — implementation, integration, and final readiness

> **Carry-forward instruction:** CP3 completes the single project documentation set begun in CP1. Preserve the CP1 problem/scope baseline and the CP2 requirement/design baseline; record implementation evidence and any deviations here. The consolidated `docs/PROJECT-DOCUMENTATION.md` is the final assembled and refined document from CP1 through CP3, not a fourth report. CP1–CP3 remain editable stage snapshots for showing progression.

## Carried-forward baseline

The final system retains CP1's four capabilities (room discovery/availability, reservation creation, viewing/cancellation, check-in), Java 21/Maven, MongoDB persistence through a repository boundary, and console interface. It implements CP2's requirements: future starts, positive durations up to four hours, no overlapping active reservations, at most three active reservations per student, and check-in within the 15-minute window.

## Integrated system and design

`Main` connects the console UI to `StudyRoomService`; `ReservationPolicy`/`StandardReservationPolicy` apply booking rules; `Reservation` and its State objects enforce lifecycle operations; `StudyRoomRepository` separates application logic from `MongoStudyRoomRepository`. The consolidated final document contains the carried-forward requirements, use cases, UML models, architecture, design decision record, MongoDB model/configuration, and requirement-to-test traceability.

## Verification and readiness evidence

| Check | Verified result |
|---|---|
| JDK used in this environment | Java 22; Maven compilation is configured with Java release 21. |
| Maven used for verification | Maven 3.9.9. |
| `mvn clean test package` | BUILD SUCCESS; 8 tests, 0 failures, 0 errors, 0 skipped. |
| MongoDB interactive smoke test | Not run: no `mongod` executable/service and `localhost:27017` is unreachable in the verification environment. |
| ZIP integrity/content | Valid archive; includes source, tests, README, Maven configuration, final docs, and editable/PDF CP1–CP3; excludes generated build output and secrets. |

These are environment-specific checks. Repeat with JDK 21 and a reachable local/Atlas MongoDB before demonstrating live persistence. Set MongoDB configuration in the local process environment or secret manager; never enter credential-bearing values into this document or archive.

## Deviations and remaining readiness items

- CP1 and CP2 scope and technology choices were retained; rule assumptions were refined into CP2 acceptance requirements and implemented as stated.
- Live MongoDB integration has not been demonstrated; this is an environment limitation, not a claim of a passing database smoke test.
- User-supplied local/Atlas connection values must remain private and are intentionally not included.
- Demo video is not included or claimed: [FILL IN: demo URL if recorded and permitted, otherwise "Not provided"].

## Individual contribution declaration

I, **Chritopher Youssef**, student number **300197431**, declare that this is my individual COMP 371 project. My personal contribution details and any course-required disclosure of permitted outside assistance should be completed here before submission:

- **Work personally completed:** [FILL IN: describe your own work accurately.]
- **Permitted outside sources/assistance to disclose:** [FILL IN: disclose as required by course policy.]

## Final stage closeout

The CP1 proposal and CP2 requirements/design have been carried forward into the consolidated final documentation and checked against the implemented system. The stage Markdown files and their PDF exports preserve that progression; `docs/documentation.pdf` is the final consolidated artifact.
