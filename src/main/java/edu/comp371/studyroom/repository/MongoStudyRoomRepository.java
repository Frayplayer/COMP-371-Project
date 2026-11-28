package edu.comp371.studyroom.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import edu.comp371.studyroom.domain.Reservation;
import edu.comp371.studyroom.domain.ReservationStatus;
import edu.comp371.studyroom.domain.Room;
import org.bson.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public final class MongoStudyRoomRepository implements StudyRoomRepository {
    private final MongoCollection<Document> rooms;
    private final MongoCollection<Document> reservations;

    public MongoStudyRoomRepository(MongoDatabase database) {
        rooms = database.getCollection("rooms");
        reservations = database.getCollection("reservations");
        seedRooms();
        reservations.createIndex(new Document("roomId", 1).append("start", 1).append("end", 1));
        reservations.createIndex(new Document("studentId", 1));
    }

    @Override
    public List<Room> findAllRooms() {
        List<Room> result = new ArrayList<>();
        for (Document document : rooms.find().sort(new Document("_id", 1))) {
            result.add(toRoom(document));
        }
        return List.copyOf(result);
    }

    @Override
    public Optional<Room> findRoomById(String roomId) {
        return Optional.ofNullable(rooms.find(Filters.eq("_id", roomId)).first()).map(this::toRoom);
    }

    @Override
    public List<Reservation> findReservationsByStudent(String studentId) {
        List<Reservation> result = new ArrayList<>();
        for (Document document : reservations.find(Filters.eq("studentId", studentId))
                .sort(new Document("start", 1))) {
            result.add(toReservation(document));
        }
        return List.copyOf(result);
    }

    @Override
    public Optional<Reservation> findReservationById(String reservationId) {
        return Optional.ofNullable(reservations.find(Filters.eq("_id", reservationId)).first())
                .map(this::toReservation);
    }

    @Override
    public List<Reservation> findOverlappingReservations(String roomId, Instant start, Instant end) {
        List<Reservation> result = new ArrayList<>();
        // Strict inequalities allow back-to-back bookings; only active reservations occupy the slot.
        var filter = Filters.and(
                Filters.eq("roomId", roomId),
                Filters.in("status", ReservationStatus.RESERVED.name(), ReservationStatus.CHECKED_IN.name()),
                Filters.lt("start", Date.from(end)),
                Filters.gt("end", Date.from(start)));
        for (Document document : reservations.find(filter)) {
            result.add(toReservation(document));
        }
        return List.copyOf(result);
    }

    @Override
    public void saveReservation(Reservation reservation) {
        Document document = new Document("_id", reservation.id())
                .append("studentId", reservation.studentId())
                .append("roomId", reservation.roomId())
                .append("start", Date.from(reservation.start()))
                .append("end", Date.from(reservation.end()))
                .append("status", reservation.status().name());
        reservations.replaceOne(Filters.eq("_id", reservation.id()), document, new ReplaceOptions().upsert(true));
    }

    private void seedRooms() {
        List<Room> defaults = List.of(
                new Room("R101", "Quiet Study", 2, List.of("Whiteboard", "Power outlets")),
                new Room("R202", "Group Study", 6, List.of("Display", "Whiteboard", "Power outlets")),
                new Room("R303", "Project Room", 4, List.of("Display", "Video conferencing")));
        for (Room room : defaults) {
            Document document = new Document("_id", room.id())
                    .append("name", room.name())
                    .append("capacity", room.capacity())
                    .append("features", room.features());
            rooms.replaceOne(Filters.eq("_id", room.id()), document, new ReplaceOptions().upsert(true));
        }
    }

    private Room toRoom(Document document) {
        return new Room(document.getString("_id"), document.getString("name"),
                document.getInteger("capacity"), document.getList("features", String.class));
    }

    private Reservation toReservation(Document document) {
        return new Reservation(document.getString("_id"), document.getString("studentId"),
                document.getString("roomId"), document.getDate("start").toInstant(),
                document.getDate("end").toInstant(),
                ReservationStatus.valueOf(document.getString("status")));
    }
}
