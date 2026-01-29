package com.example.dreamscape_1.models;

public enum FlightStatus {
    SCHEDULED,
    ACTIVE,
    LANDED,
    CANCELLED,
    INCIDENT,
    DIVERTED,
    UNKNOWN;

    public static FlightStatus fromApiString(String status) {
        if (status == null) return UNKNOWN;

        return switch (status.toLowerCase()) {
            case "scheduled" -> SCHEDULED;
            case "active" -> ACTIVE;
            case "landed" -> LANDED;
            case "cancelled" -> CANCELLED;
            case "incident" -> INCIDENT;
            case "diverted" -> DIVERTED;
            default -> UNKNOWN;
        };
    }
}