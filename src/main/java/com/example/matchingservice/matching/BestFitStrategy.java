package com.example.matchingservice.matching;

import java.util.List;

public class BestFitStrategy implements MatchingStrategy {

    @Override
    public List<Shelter> choose(OfferPosted offer, List<Shelter> eligible) {
        Shelter best = null;
        for (Shelter shelter : eligible) {
            if (shelter.capacity() < offer.quantity()) {
                continue;
            }
            if (best == null || isBetter(shelter, best)) {
                best = shelter;
            }
        }
        if (best == null) {
            return List.of();
        }
        return List.of(best);
    }

    private boolean isBetter(Shelter shelter, Shelter best) {
        if (shelter.capacity() != best.capacity()) {
            return shelter.capacity() < best.capacity();
        }
        if (!shelter.closesAt().equals(best.closesAt())) {
            return shelter.closesAt().isAfter(best.closesAt());
        }
        return shelter.id() < best.id();
    }
}
