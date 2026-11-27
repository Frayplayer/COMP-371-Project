package edu.comp371.studyroom.domain;

import java.util.List;

public record Room(String id, String name, int capacity, List<String> features) {
    public Room {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Room id and name are required.");
        }
        if (capacity < 1) {
            throw new IllegalArgumentException("Room capacity must be positive.");
        }
        features = List.copyOf(features);
    }
}
