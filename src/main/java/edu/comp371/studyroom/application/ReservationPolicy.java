package edu.comp371.studyroom.application;

import edu.comp371.studyroom.domain.Reservation;

import java.time.Instant;
import java.util.List;

public interface ReservationPolicy {
    void validateSlot(Instant start, Instant end, Instant now);

    void validateStudent(String studentId, List<Reservation> studentReservations);

    void validate(String studentId, Instant start, Instant end, Instant now, List<Reservation> studentReservations);
}
