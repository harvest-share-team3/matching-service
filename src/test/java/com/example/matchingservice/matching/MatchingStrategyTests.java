package com.example.matchingservice.matching;

import java.time.Instant;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MatchingStrategyTests {

    static final Shelter SMALL = new Shelter(1L, "Small", "small", LocalTime.MIN, LocalTime.MAX, 10, Storage.CHILLED);
    static final Shelter MEDIUM = new Shelter(2L, "Medium", "medium", LocalTime.of(9, 0), LocalTime.of(17, 0), 15, Storage.AMBIENT);
    static final Shelter LATE = new Shelter(3L, "Late", "late", LocalTime.of(9, 0), LocalTime.of(22, 0), 15, Storage.AMBIENT);
    static final Shelter LARGE = new Shelter(4L, "Large", "large", LocalTime.MIN, LocalTime.MAX, 50, Storage.FROZEN);

    @Test
    void whenBroadcastThenEveryEligibleShelter() {
        var chosen = new BroadcastStrategy().choose(offer(10), List.of(SMALL, MEDIUM, LARGE));

        assertThat(chosen).containsExactly(SMALL, MEDIUM, LARGE);
    }

    @Test
    void whenBestFitThenShelterWithLeastSpareCapacity() {
        var chosen = new BestFitStrategy().choose(offer(12), List.of(SMALL, MEDIUM, LARGE));

        assertThat(chosen).containsExactly(MEDIUM);
    }

    @Test
    void whenBestFitTiesThenShelterOpenLongest() {
        var chosen = new BestFitStrategy().choose(offer(12), List.of(MEDIUM, LATE, LARGE));

        assertThat(chosen).containsExactly(LATE);
    }

    @Test
    void whenNoShelterEligibleThenNothingChosen() {
        assertThat(new BestFitStrategy().choose(offer(12), List.of())).isEmpty();
        assertThat(new BroadcastStrategy().choose(offer(12), List.of())).isEmpty();
    }

    @Test
    void whenTwentySimulatedOffersThenBestFitNotifiesFewerSheltersWithoutLosingOffers() {
        var shelters = List.of(SMALL, MEDIUM, LATE, LARGE);
        var random = new Random(466);
        int broadcastNotified = 0;
        int broadcastMatched = 0;
        int bestFitNotified = 0;
        int bestFitMatched = 0;
        for (int i = 0; i < 20; i++) {
            var offer = offer(1 + random.nextInt(50));
            var eligible = new ArrayList<Shelter>();
            for (var shelter : shelters) {
                if (shelter.capacity() >= offer.quantity()) {
                    eligible.add(shelter);
                }
            }
            var broadcast = new BroadcastStrategy().choose(offer, eligible);
            var bestFit = new BestFitStrategy().choose(offer, eligible);
            broadcastNotified += broadcast.size();
            bestFitNotified += bestFit.size();
            if (!broadcast.isEmpty()) {
                broadcastMatched++;
            }
            if (!bestFit.isEmpty()) {
                bestFitMatched++;
            }
        }
        System.out.printf("broadcast: %d offers matched, %d shelters notified%n", broadcastMatched, broadcastNotified);
        System.out.printf("best fit:  %d offers matched, %d shelters notified%n", bestFitMatched, bestFitNotified);

        assertThat(bestFitMatched).isEqualTo(broadcastMatched);
        assertThat(bestFitNotified).isLessThan(broadcastNotified);
    }

    static OfferPosted offer(int quantity) {
        return new OfferPosted(UUID.randomUUID(), 1L, "Bread", quantity, "bakery", Instant.now().plusSeconds(3600), "david");
    }
}
