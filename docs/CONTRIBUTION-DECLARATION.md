# Final Contribution Declaration

> **Draft for student review.** The contribution descriptions below summarize deliverables present in the repository; they are not an independent verification of who performed each task. Christopher should confirm or revise the summary to reflect his own work before completing the declaration fields.

## 1. Project Identification

| Item | Information |
|---|---|
| Project title | Study Room Reservation System |
| Project type | [x] Individual [ ] Team |
| Student | Christopher Youssef — 300197431 |
| Team members | Not applicable — individual project |

## 2. My Substantive Contributions

Review and edit these project-evidence summaries so they accurately describe your own substantive work before signing.

| Area | Project evidence for student review |
|---|---|
| Requirements / modelling | Project documentation defines room discovery, availability, reservation, cancellation, and check-in requirements and use cases. Domain, state, sequence, and activity diagrams are included as editable Mermaid sources and rendered SVGs. |
| Design / architecture | The documented design separates console, application, domain, and repository responsibilities. `StudyRoomRepository` is the persistence boundary; Strategy and State patterns are represented in the implementation. |
| Implementation | The repository contains a Java 21-targeted Maven console system with room browsing, availability search, reservation creation/listing/cancellation, and check-in workflows. |
| Persistence / testing / integration | `MongoStudyRoomRepository` maps room and reservation records, seeds rooms, creates indexes, and reads connection settings from environment variables. Eight JUnit service tests use an in-memory repository. Live MongoDB connectivity and persistence across restarts have not been verified. |
| Documentation / demonstration | The repository contains the consolidated final documentation, CP1–CP3 stage documents and PDFs, diagram sources/exports, and a submission ZIP. A demo recording or URL has not been provided. |

## 3. Understanding Check

The following traces show how selected requirements are reflected in design, implementation, and test evidence. Confirm that you understand and can explain these paths.

| Requirement / use case | Design / UML | Implementation | Test evidence |
|---|---|---|---|
| FR-2 / UC-1: find an available room and reject active overlaps. | Booking sequence/activity; strict interval-overlap rule; Repository boundary. | `StudyRoomService.findAvailableRooms`; `MongoStudyRoomRepository.findOverlappingReservations`. | `createsReservationAndMakesRoomUnavailable`; `rejectsOverlappingReservation`; `cancellationReleasesTimeSlot`. |
| FR-3 / UC-1: reserve only when time, student limit, and room availability pass. | Booking activity workflow; `ReservationPolicy` Strategy. | `StudyRoomService.reserve`; `StandardReservationPolicy`; `StudyRoomRepository.saveReservation`. | `rejectsReservationLongerThanFourHours`; `enforcesThreeActiveReservationsPerStudent`; `rejectsOverlappingReservation`. |

## 4. Team Contribution Observations

Not applicable — this is an individual project. No team-member percentages are used.

## 5. Declaration

**Declaration text — review for accuracy before completing:**  
I declare that this submission reflects my individual work, except for any assistance or sources that I have disclosed as required by the course. I have reviewed the contribution summary and understanding check above and confirm that they accurately describe my work.

**Name / signature:** ______________________________________________

**Date:** ____________________
