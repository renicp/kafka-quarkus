package com.example.domain.model;

public enum EventType {
    CREATE, UPDATE, DELETE, UNKNOWN;

    public static EventType fromName(String name) {
        if (name == null) return UNKNOWN;
        return switch (name.toLowerCase()) {
            case "create" -> CREATE;
            case "update" -> UPDATE;
            case "delete" -> DELETE;
            default -> UNKNOWN;
        };
    }
}
