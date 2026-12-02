package edu.comp371.studyroom.application;

import edu.comp371.studyroom.domain.Reservation;
import edu.comp371.studyroom.domain.ReservationStatus;
import edu.comp371.studyroom.domain.Room;
import edu.comp371.studyroom.repository.StudyRoomRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class StudyRoomService {
    private final StudyRoomRepository repository;
    private final ReservationPolicy policy;
    private final Clock clock;

    public StudyRoomService(StudyRoomRepository repository, ReservationPolicy policy, Clock clock) {
        this.repository = repository;
        this.policy = policy;
        this.clock = clock;
    }

    public List<Room> listRooms() {
        return repository.findAllRooms();
    }

    public List<Room> findAvailableRooms(Instant start, Instant end) {
        policy.validateSlot(start, end, clock.instant());
        return repository.findAllRooms().stream()
                .filter(room -> repository.findOverlappingReservations(room.id(), start, end).isEmpty())
                .toList();
    }

    public Reservation reserve(String studentId, String roomId, Instant start, Instant end) {
        repository.findRoomById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown room: " + roomId));
        List<Reservation> studentReservations = repository.findReservationsByStudent(studentId);
        Instant now = clock.instant();
        completeDueReservations(studentReservations, now);
        policy.validate(studentId, start, end, now, studentReservations);
        if (!repository.findOverlappingReservations(roomId, start, end).isEmpty()) {
            throw new IllegalStateException("That room is already reserved for the selected time.");
        }
        Reservation reservation = Reservation.reserve(studentId, roomId, start, end);
        repository.saveReservation(reservation);
        return reservation;
    }

    public List<Reservation> reservationsFor(String studentId) {
        List<Reservation> reservations = repository.findReservationsByStudent(studentId);
        completeDueReservations(reservations, clock.instant());
        return reservations;
    }

    public Reservation cancel(String studentId, String reservationId) {
        Reservation reservation = ownedReservation(studentId, reservationId);
        reservation.cancel();
        repository.saveReservation(reservation);
        return reservation;
    }

    public Reservation checkIn(String studentId, String reservationId) {
        Reservation reservation = ownedReservation(studentId, reservationId);
        reservation.checkIn(clock.instant());
        repository.saveReservation(reservation);
        return reservation;
    }

    private Reservation ownedReservation(String studentId, String reservationId) {
        Reservation reservation = repository.findReservationById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));
        if (!reservation.studentId().equals(studentId)) {
            throw new IllegalArgumentException("That reservation belongs to another student.");
        }
        completeIfDue(reservation, clock.instant());
        return reservation;
    }

    private void completeDueReservations(List<Reservation> reservations, Instant now) {
        reservations.forEach(reservation -> completeIfDue(reservation, now));
    }

    private void completeIfDue(Reservation reservation, Instant now) {
        if (reservation.status() == ReservationStatus.CHECKED_IN && !now.isBefore(reservation.end())) {
            reservation.complete(now);
            repository.saveReservation(reservation);
        }
    }
}
