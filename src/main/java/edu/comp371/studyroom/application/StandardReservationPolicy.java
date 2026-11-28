package edu.comp371.studyroom.application;

import edu.comp371.studyroom.domain.Reservation;
import edu.comp371.studyroom.domain.ReservationStatus;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public final class StandardReservationPolicy implements ReservationPolicy {
    // Keep booking limits in the policy strategy so alternate policies can replace them independently.
    private static final Duration MAX_DURATION = Duration.ofHours(4);
    private static final int MAX_ACTIVE_RESERVATIONS = 3;

    @Override
    public void validate(String studentId, Instant start, Instant end, Instant now,
                         List<Reservation> studentReservations) {
        validateSlot(start, end, now);
        validateStudent(studentId, studentReservations);
    }

    @Override
    public void validateSlot(Instant start, Instant end, Instant now) {
        if (start == null || end == null || now == null) {
            throw new IllegalArgumentException("Start, end, and current time are required.");
        }
        if (!start.isAfter(now)) {
            throw new IllegalArgumentException("Reservations must start in the future.");
        }
        Duration duration = Duration.between(start, end);
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("Reservation end must be after its start.");
        }
        if (duration.compareTo(MAX_DURATION) > 0) {
            throw new IllegalArgumentException("A reservation cannot exceed four hours.");
        }
    }

    @Override
    public void validateStudent(String studentId, List<Reservation> studentReservations) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student id is required.");
        }
        long activeCount = studentReservations.stream()
                .filter(reservation -> reservation.status() == ReservationStatus.RESERVED
                        || reservation.status() == ReservationStatus.CHECKED_IN)
                .count();
        if (activeCount >= MAX_ACTIVE_RESERVATIONS) {
            throw new IllegalArgumentException("A student may hold at most three active reservations.");
        }
    }
}
