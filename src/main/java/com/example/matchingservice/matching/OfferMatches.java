package com.example.matchingservice.matching;

import java.time.Instant;
import java.util.List;

public record OfferMatches(
        Long offerId,
        String title,
        int quantity,
        String category,
        Instant goodUntil,
        List<MatchedShelter> shelters) {

    public record MatchedShelter(Long id, String name) {
    }
}
