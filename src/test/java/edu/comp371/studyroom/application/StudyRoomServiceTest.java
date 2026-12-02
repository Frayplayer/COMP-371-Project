package edu.comp371.studyroom.application;

import edu.comp371.studyroom.domain.Reservation;
import edu.comp371.studyroom.domain.ReservationStatus;
import edu.comp371.studyroom.domain.Room;
import edu.comp371.studyroom.repository.StudyRoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudyRoomServiceTest {
    private static final Instant NOW = Instant.parse("2026-04-10T12:00:00Z");
    private MemoryRepository repository;
    private StudyRoomService service;

    @BeforeEach
    void setUp() {
        repository = new MemoryRepository();
        service = new StudyRoomService(repository, new StandardReservationPolicy(),
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void createsReservationAndMakesRoomUnavailable() {
        Reservation reservation = service.reserve("student-1", "R101",
                NOW.plusSeconds(3600), NOW.plusSeconds(7200));

        assertEquals(ReservationStatus.RESERVED, reservation.status());
        assertEquals(List.of("R202"), service.findAvailableRooms(NOW.plusSeconds(3600),
                NOW.plusSeconds(7200)).stream().map(Room::id).toList());
    }

    @Test
    void rejectsOverlappingReservation() {
        service.reserve("student-1", "R101", NOW.plusSeconds(3600), NOW.plusSeconds(7200));

        assertThrows(IllegalStateException.class, () -> service.reserve("student-2", "R101",
                NOW.plusSeconds(5400), NOW.plusSeconds(9000)));
    }

    @Test
    void rejectsReservationLongerThanFourHours() {
        assertThrows(IllegalArgumentException.class, () -> service.reserve("student-1", "R101",
                NOW.plusSeconds(3600), NOW.plusSeconds(3600 + 4 * 3600 + 1)));
    }

    @Test
    void cancellationReleasesTimeSlot() {
        Reservation reservation = service.reserve("student-1", "R101",
                NOW.plusSeconds(3600), NOW.plusSeconds(7200));
        service.cancel("student-1", reservation.id());

        assertEquals(ReservationStatus.CANCELLED,
                repository.findReservationById(reservation.id()).orElseThrow().status());
        assertEquals(2, service.findAvailableRooms(NOW.plusSeconds(3600),
                NOW.plusSeconds(7200)).size());
    }

    @Test
    void rejectsCheckInOutsideWindow() {
        Reservation reservation = service.reserve("student-1", "R101",
                NOW.plusSeconds(3600), NOW.plusSeconds(7200));

        assertThrows(IllegalStateException.class, () -> service.checkIn("student-1", reservation.id()));
    }

    @Test
    void acceptsCheckInAtStartOfCheckInWindow() {
        Reservation reservation = service.reserve("student-1", "R101",
                NOW.plusSeconds(15 * 60), NOW.plusSeconds(75 * 60));

        assertEquals(ReservationStatus.CHECKED_IN, service.checkIn("student-1", reservation.id()).status());
    }

    @Test
    void checkedInRemainsActiveBeforeEnd() {
        Reservation reservation = checkedInReservationEndingAt(NOW.plusSeconds(45 * 60));
        StudyRoomService justBeforeEnd = serviceAt(reservation.end().minusNanos(1));

        assertEquals(ReservationStatus.CHECKED_IN,
                justBeforeEnd.reservationsFor("student-1").get(0).status());
    }

    @Test
    void checkedInCompletesAtEnd() {
        Reservation reservation = checkedInReservationEndingAt(NOW.plusSeconds(45 * 60));
        StudyRoomService atEnd = serviceAt(reservation.end());

        assertEquals(ReservationStatus.COMPLETED, atEnd.reservationsFor("student-1").get(0).status());
        assertEquals(ReservationStatus.COMPLETED,
                repository.findReservationById(reservation.id()).orElseThrow().status());
    }

    @Test
    void checkedInCompletesAfterEndIdempotently() {
        Reservation reservation = checkedInReservationEndingAt(NOW.plusSeconds(45 * 60));
        StudyRoomService afterEnd = serviceAt(reservation.end().plusSeconds(1));

        assertEquals(ReservationStatus.COMPLETED, afterEnd.reservationsFor("student-1").get(0).status());
        assertEquals(ReservationStatus.COMPLETED, afterEnd.reservationsFor("student-1").get(0).status());
    }

    @Test
    void dueCheckInCompletesBeforeActiveLimit() {
        Reservation due = checkedInReservationEndingAt(NOW.plusSeconds(45 * 60));
        service.reserve("student-1", "R101", NOW.plusSeconds(60 * 60), NOW.plusSeconds(90 * 60));
        service.reserve("student-1", "R101", NOW.plusSeconds(2 * 60 * 60), NOW.plusSeconds(150 * 60));
        StudyRoomService afterEnd = serviceAt(due.end());

        Reservation next = afterEnd.reserve("student-1", "R101",
                NOW.plusSeconds(3 * 60 * 60), NOW.plusSeconds(210 * 60));

        assertEquals(ReservationStatus.RESERVED, next.status());
        assertEquals(ReservationStatus.COMPLETED,
                repository.findReservationById(due.id()).orElseThrow().status());
    }

    @Test
    void reservedRemainsReservedAfterEnd() {
        Reservation reservation = service.reserve("student-1", "R101",
                NOW.plusSeconds(15 * 60), NOW.plusSeconds(45 * 60));
        StudyRoomService afterEnd = serviceAt(reservation.end().plusSeconds(1));

        assertEquals(ReservationStatus.RESERVED, afterEnd.reservationsFor("student-1").get(0).status());
    }

    @Test
    void rejectsCancellationByAnotherStudent() {
        Reservation reservation = service.reserve("student-1", "R101",
                NOW.plusSeconds(3600), NOW.plusSeconds(7200));

        assertThrows(IllegalArgumentException.class, () -> service.cancel("student-2", reservation.id()));
    }

    @Test
    void enforcesThreeActiveReservationsPerStudent() {
        service.reserve("student-1", "R101", NOW.plusSeconds(3600), NOW.plusSeconds(7200));
        service.reserve("student-1", "R101", NOW.plusSeconds(3 * 3600), NOW.plusSeconds(4 * 3600));
        service.reserve("student-1", "R101", NOW.plusSeconds(5 * 3600), NOW.plusSeconds(6 * 3600));

        assertThrows(IllegalArgumentException.class, () -> service.reserve("student-1", "R101",
                NOW.plusSeconds(7 * 3600), NOW.plusSeconds(8 * 3600)));
    }

    private Reservation checkedInReservationEndingAt(Instant end) {
        Reservation reservation = service.reserve("student-1", "R101", NOW.plusSeconds(15 * 60), end);
        return service.checkIn("student-1", reservation.id());
    }

    private StudyRoomService serviceAt(Instant now) {
        return new StudyRoomService(repository, new StandardReservationPolicy(), Clock.fixed(now, ZoneOffset.UTC));
    }

    private static final class MemoryRepository implements StudyRoomRepository {
        private final List<Room> rooms = List.of(
                new Room("R101", "Quiet Study", 2, List.of("Whiteboard")),
                new Room("R202", "Group Study", 6, List.of("Display")));
        private final List<Reservation> reservations = new ArrayList<>();

        @Override
        public List<Room> findAllRooms() {
            return rooms;
        }

        @Override
        public Optional<Room> findRoomById(String roomId) {
            return rooms.stream().filter(room -> room.id().equals(roomId)).findFirst();
        }

        @Override
        public List<Reservation> findReservationsByStudent(String studentId) {
            return reservations.stream().filter(reservation -> reservation.studentId().equals(studentId)).toList();
        }

        @Override
        public Optional<Reservation> findReservationById(String reservationId) {
            return reservations.stream().filter(reservation -> reservation.id().equals(reservationId)).findFirst();
        }

        @Override
        public List<Reservation> findOverlappingReservations(String roomId, Instant start, Instant end) {
            return reservations.stream()
                    .filter(reservation -> reservation.roomId().equals(roomId))
                    .filter(reservation -> reservation.status() == ReservationStatus.RESERVED
                            || reservation.status() == ReservationStatus.CHECKED_IN)
                    .filter(reservation -> reservation.start().isBefore(end) && reservation.end().isAfter(start))
                    .toList();
        }

        @Override
        public void saveReservation(Reservation reservation) {
            reservations.removeIf(existing -> existing.id().equals(reservation.id()));
            reservations.add(reservation);
        }
    }
}
