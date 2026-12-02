package edu.comp371.studyroom.domain;

import java.time.Duration;
import java.time.Instant;

public final class ReservationStates {
    // These shared state objects are safe because they are stateless; reservation data stays in Reservation.
    private static final ReservationState RESERVED = new Reserved();
    private static final ReservationState CHECKED_IN = new CheckedIn();
    private static final ReservationState CANCELLED = new Cancelled();
    private static final ReservationState COMPLETED = new Completed();

    private ReservationStates() {
    }

    public static ReservationState forStatus(ReservationStatus status) {
        return switch (status) {
            case RESERVED -> RESERVED;
            case CHECKED_IN -> CHECKED_IN;
            case CANCELLED -> CANCELLED;
            case COMPLETED -> COMPLETED;
        };
    }

    private static final class Reserved implements ReservationState {
        @Override
        public ReservationStatus status() {
            return ReservationStatus.RESERVED;
        }

        @Override
        public ReservationState cancel() {
            return CANCELLED;
        }

        @Override
        public ReservationState checkIn(Instant start, Instant now) {
            if (now.isBefore(start.minus(Duration.ofMinutes(15)))
                    || now.isAfter(start.plus(Duration.ofMinutes(15)))) {
                throw new IllegalStateException("Check-in is available from 15 minutes before to 15 minutes after the start.");
            }
            return CHECKED_IN;
        }

        @Override
        public ReservationState complete(Instant end, Instant now) {
            throw new IllegalStateException("A reservation must be checked in before it can be completed.");
        }
    }

    private static final class CheckedIn implements ReservationState {
        @Override
        public ReservationStatus status() {
            return ReservationStatus.CHECKED_IN;
        }

        @Override
        public ReservationState cancel() {
            throw new IllegalStateException("A checked-in reservation cannot be cancelled.");
        }

        @Override
        public ReservationState checkIn(Instant start, Instant now) {
            throw new IllegalStateException("This reservation is already checked in.");
        }

        @Override
        public ReservationState complete(Instant end, Instant now) {
            if (now.isBefore(end)) {
                throw new IllegalStateException("A checked-in reservation cannot be completed before its scheduled end.");
            }
            return COMPLETED;
        }
    }

    private static final class Cancelled implements ReservationState {
        @Override
        public ReservationStatus status() {
            return ReservationStatus.CANCELLED;
        }

        @Override
        public ReservationState cancel() {
            throw new IllegalStateException("This reservation is already cancelled.");
        }

        @Override
        public ReservationState checkIn(Instant start, Instant now) {
            throw new IllegalStateException("A cancelled reservation cannot be checked in.");
        }

        @Override
        public ReservationState complete(Instant end, Instant now) {
            throw new IllegalStateException("A cancelled reservation cannot be completed.");
        }
    }

    private static final class Completed implements ReservationState {
        @Override
        public ReservationStatus status() {
            return ReservationStatus.COMPLETED;
        }

        @Override
        public ReservationState cancel() {
            throw new IllegalStateException("A completed reservation cannot be cancelled.");
        }

        @Override
        public ReservationState checkIn(Instant start, Instant now) {
            throw new IllegalStateException("A completed reservation cannot be checked in.");
        }

        @Override
        public ReservationState complete(Instant end, Instant now) {
            return this;
        }
    }
}
