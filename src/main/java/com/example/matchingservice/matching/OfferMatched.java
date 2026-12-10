package com.example.matchingservice.matching;

import java.util.UUID;

public record OfferMatched(UUID eventId, Long offerId, Long receiverId) {
}
