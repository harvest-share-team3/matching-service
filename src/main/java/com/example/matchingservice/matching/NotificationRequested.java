package com.example.matchingservice.matching;

import java.time.Instant;
import java.util.UUID;

public record NotificationRequested(
        UUID eventId,
        String recipient,
        String type,
        String message,
        Instant createdAt) {
}
