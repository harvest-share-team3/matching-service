package com.example.matchingservice.matching;

import java.util.Comparator;
import java.util.List;

public class BestFitStrategy implements MatchingStrategy {

    @Override
    public List<Shelter> choose(OfferPosted offer, List<Shelter> eligible) {
        return eligible.stream()
                .filter(s -> s.capacity() >= offer.quantity())
                .min(Comparator.comparingInt((Shelter s) -> s.capacity() - offer.quantity())
                        .thenComparing(Shelter::closesAt, Comparator.reverseOrder())
                        .thenComparing(Shelter::id))
                .map(List::of)
                .orElse(List.of());
    }
}
