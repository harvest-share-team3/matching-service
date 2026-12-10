package com.example.matchingservice.matching;

import java.time.Instant;
import java.util.UUID;

public record OfferPosted(
        UUID eventId,
        Long offerId,
        String title,
        int quantity,
        String category,
        Instant goodUntil,
        String donor) {
}
