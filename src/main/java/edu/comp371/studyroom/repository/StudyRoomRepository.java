package edu.comp371.studyroom.repository;

import edu.comp371.studyroom.domain.Reservation;
import edu.comp371.studyroom.domain.Room;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface StudyRoomRepository {
    List<Room> findAllRooms();

    Optional<Room> findRoomById(String roomId);

    List<Reservation> findReservationsByStudent(String studentId);

    Optional<Reservation> findReservationById(String reservationId);

    List<Reservation> findOverlappingReservations(String roomId, Instant start, Instant end);

    void saveReservation(Reservation reservation);
}
