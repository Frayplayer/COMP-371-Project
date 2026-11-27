package edu.comp371.studyroom;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import edu.comp371.studyroom.application.StandardReservationPolicy;
import edu.comp371.studyroom.application.StudyRoomService;
import edu.comp371.studyroom.domain.Reservation;
import edu.comp371.studyroom.domain.Room;
import edu.comp371.studyroom.repository.MongoStudyRoomRepository;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public final class Main {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Main() {
    }

    public static void main(String[] args) {
        String uri = System.getenv().getOrDefault("MONGODB_URI", "mongodb://localhost:27017");
        String databaseName = System.getenv().getOrDefault("MONGODB_DATABASE", "study_room_reservation");
        try (MongoClient client = MongoClients.create(uri);
             Scanner scanner = new Scanner(System.in)) {
            StudyRoomService service = new StudyRoomService(
                    new MongoStudyRoomRepository(client.getDatabase(databaseName)),
                    new StandardReservationPolicy(), Clock.systemUTC());
            runMenu(scanner, service);
        } catch (RuntimeException exception) {
            System.err.println("Could not start the application: " + exception.getMessage());
            System.err.println("Confirm MongoDB is running and MONGODB_URI is configured.");
            System.exit(1);
        }
    }

    private static void runMenu(Scanner scanner, StudyRoomService service) {
        System.out.println("Study Room Reservation System");
        String studentId = readRequired(scanner, "Student ID: ");
        boolean running = true;
        while (running) {
            System.out.println("\n1) List rooms  2) Find availability  3) Reserve room");
            System.out.println("4) View my reservations  5) Cancel reservation  6) Check in  0) Exit");
            String choice = readRequired(scanner, "Choose: ");
            try {
                switch (choice) {
                    case "1" -> printRooms(service.listRooms());
                    case "2" -> printRooms(service.findAvailableRooms(readInstant(scanner, "Start (yyyy-MM-dd HH:mm): "),
                            readInstant(scanner, "End   (yyyy-MM-dd HH:mm): ")));
                    case "3" -> reserve(scanner, service, studentId);
                    case "4" -> printReservations(service.reservationsFor(studentId));
                    case "5" -> printReservation(service.cancel(studentId,
                            readRequired(scanner, "Reservation ID: ")));
                    case "6" -> printReservation(service.checkIn(studentId,
                            readRequired(scanner, "Reservation ID: ")));
                    case "0" -> running = false;
                    default -> System.out.println("Choose one of the listed options.");
                }
            } catch (DateTimeException | IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Not completed: " + exception.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private static void reserve(Scanner scanner, StudyRoomService service, String studentId) {
        printRooms(service.listRooms());
        String roomId = readRequired(scanner, "Room ID: ");
        Instant start = readInstant(scanner, "Start (yyyy-MM-dd HH:mm): ");
        Instant end = readInstant(scanner, "End   (yyyy-MM-dd HH:mm): ");
        printReservation(service.reserve(studentId, roomId, start, end));
    }

    private static Instant readInstant(Scanner scanner, String prompt) {
        LocalDateTime local = LocalDateTime.parse(readRequired(scanner, prompt), DATE_FORMAT);
        return local.atZone(ZoneId.systemDefault()).toInstant();
    }

    private static String readRequired(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine().trim();
        if (value.isBlank()) {
            throw new IllegalArgumentException("A value is required.");
        }
        return value;
    }

    private static void printRooms(List<Room> rooms) {
        if (rooms.isEmpty()) {
            System.out.println("No rooms are available for that time.");
            return;
        }
        rooms.forEach(room -> System.out.printf("%s | %s | capacity %d | %s%n",
                room.id(), room.name(), room.capacity(), String.join(", ", room.features())));
    }

    private static void printReservations(List<Reservation> reservations) {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }
        reservations.forEach(Main::printReservation);
    }

    private static void printReservation(Reservation reservation) {
        System.out.printf("%s | room %s | %s - %s | %s%n", reservation.id(), reservation.roomId(),
                reservation.start(), reservation.end(), reservation.status());
    }
}
