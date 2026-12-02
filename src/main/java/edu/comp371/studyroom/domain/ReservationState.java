package edu.comp371.studyroom.domain;

import java.time.Instant;

public interface ReservationState {
    ReservationStatus status();

    ReservationState cancel();

    ReservationState checkIn(Instant start, Instant now);

    ReservationState complete(Instant end, Instant now);
}
