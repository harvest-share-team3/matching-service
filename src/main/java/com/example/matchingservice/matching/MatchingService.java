package com.example.matchingservice.matching;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchingService {

    private static final Logger log = LoggerFactory.getLogger(MatchingService.class);

    private final ShelterRepository shelters;
    private final MatchRepository matches;
    private final MatchingStrategy strategy;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public MatchingService(ShelterRepository shelters, MatchRepository matches, MatchingStrategy strategy,
            ApplicationEventPublisher events, Clock clock) {
        this.shelters = shelters;
        this.matches = matches;
        this.strategy = strategy;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public void match(OfferPosted offer) {
        if (!matches.firstTime(offer.eventId())) {
            log.info("Duplicate event {}: ignored", offer.eventId());
            return;
        }
        matches.saveOffer(offer);
        var now = Instant.now(clock);
        if (!offer.goodUntil().isAfter(now)) {
            log.info("Offer {} has expired, not matched", offer.offerId());
            return;
        }
        var eligible = shelters.eligible(offer.category(), offer.quantity(), LocalTime.ofInstant(now, clock.getZone()));
        var chosen = strategy.choose(offer, eligible);
        if (chosen.isEmpty()) {
            log.info("Offer {} has no eligible shelter", offer.offerId());
            return;
        }
        for (var shelter : chosen) {
            matches.saveMatch(offer.offerId(), shelter.id());
            events.publishEvent(new OfferMatched(UUID.randomUUID(), offer.offerId(), shelter.id()));
            events.publishEvent(new NotificationRequested(UUID.randomUUID(), shelter.account(),
                    "DONATION_RECEIVED", "Your shelter has received a donation: " + offer.title(), now));
            log.info("Offer {} matched with shelter {}", offer.offerId(), shelter.name());
        }
    }

    public Eligibility eligibility(String account, String category) {
        var shelter = shelters.findByAccount(account).orElseThrow(() -> new ShelterNotFoundException(account));
        return new Eligibility(account, category, shelters.accepts(shelter.id(), category));
    }

    public OfferMatches matches(long offerId) {
        return matches.find(offerId).orElseThrow(() -> new OfferNotFoundException(offerId));
    }
}
