package edu.comp371.studyroom.domain;

import java.time.Instant;
import java.util.Objects;

public final class Reservation {
    private final String id;
    private final String studentId;
    private final String roomId;
    private final Instant start;
    private final Instant end;
    private ReservationState state;

    public Reservation(String id, String studentId, String roomId, Instant start, Instant end,
                       ReservationStatus status) {
        if (id == null || id.isBlank() || studentId == null || studentId.isBlank()
                || roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("Reservation id, student id and room id are required.");
        }
        this.id = id;
        this.studentId = studentId;
        this.roomId = roomId;
        this.start = Objects.requireNonNull(start, "start is required");
        this.end = Objects.requireNonNull(end, "end is required");
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Reservation end must be after its start.");
        }
        this.state = ReservationStates.forStatus(Objects.requireNonNull(status, "status is required"));
    }

    public static Reservation reserve(String studentId, String roomId, Instant start, Instant end) {
        return new Reservation(java.util.UUID.randomUUID().toString(), studentId, roomId, start, end,
                ReservationStatus.RESERVED);
    }

    public void cancel() {
        state = state.cancel();
    }

    public void checkIn(Instant now) {
        state = state.checkIn(start, now);
    }

    public void complete(Instant now) {
        state = state.complete(end, now);
    }

    public String id() {
        return id;
    }

    public String studentId() {
        return studentId;
    }

    public String roomId() {
        return roomId;
    }

    public Instant start() {
        return start;
    }

    public Instant end() {
        return end;
    }

    public ReservationStatus status() {
        return state.status();
    }
}
