package com.example.matchingservice.matching;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.cloud.stream.binder.test.InputDestination;
import org.springframework.cloud.stream.binder.test.OutputDestination;
import org.springframework.cloud.stream.binder.test.TestChannelBinderConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import({TestChannelBinderConfiguration.class, MatchingServiceTests.NoonClock.class})
@Testcontainers
class MatchingServiceTests {

    static final Instant NOON = Instant.parse("2026-12-10T12:00:00Z");

    @TestConfiguration
    static class NoonClock {

        @Bean
        @Primary
        Clock noon() {
            return Clock.fixed(NOON, ZoneOffset.UTC);
        }
    }

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17");

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Autowired
    InputDestination input;

    @Autowired
    OutputDestination output;

    @Autowired
    ObjectMapper json;

    @Autowired
    JdbcClient jdbc;

    @Test
    void whenOfferPostedThenBestShelterMatchedAndBothEventsPublished() throws Exception {
        var offer = offer(101L, "Bread", 12, "bakery", NOON.plusSeconds(3600));

        input.send(new GenericMessage<>(json.writeValueAsBytes(offer)), "offer-posted");

        var matched = output.receive(2000, "offer-matched");
        var notification = output.receive(2000, "notification-requested");
        assertThat(matched).isNotNull();
        assertThat(notification).isNotNull();
        var matchedEvent = json.readValue(matched.getPayload(), OfferMatched.class);
        var notificationEvent = json.readValue(notification.getPayload(), NotificationRequested.class);
        assertThat(matchedEvent.offerId()).isEqualTo(101L);
        assertThat(matchedEvent.receiverId()).isEqualTo(3L);
        assertThat(notificationEvent.recipient()).isEqualTo("campus");
        assertThat(notificationEvent.type()).isEqualTo("DONATION_RECEIVED");
        assertThat(matches(101L)).isEqualTo(1);
    }

    @Test
    void whenSameEventDeliveredTwiceThenSecondIgnored() throws Exception {
        var offer = offer(102L, "Soup", 5, "cooked", NOON.plusSeconds(3600));

        input.send(new GenericMessage<>(json.writeValueAsBytes(offer)), "offer-posted");
        assertThat(output.receive(2000, "offer-matched")).isNotNull();
        assertThat(output.receive(2000, "notification-requested")).isNotNull();

        input.send(new GenericMessage<>(json.writeValueAsBytes(offer)), "offer-posted");

        assertThat(output.receive(500, "offer-matched")).isNull();
        assertThat(output.receive(500, "notification-requested")).isNull();
        assertThat(matches(102L)).isEqualTo(1);
    }

    @Test
    void whenOfferExpiredThenNotMatched() throws Exception {
        var offer = offer(103L, "Milk", 1, "dairy", NOON.minusSeconds(60));

        input.send(new GenericMessage<>(json.writeValueAsBytes(offer)), "offer-posted");

        assertThat(output.receive(500, "offer-matched")).isNull();
        assertThat(matches(103L)).isEqualTo(0);
        assertThat(offers(103L)).isEqualTo(1);
    }

    @Test
    void whenNoShelterCanTakeItThenOfferKeptWithoutMatch() throws Exception {
        var offer = offer(104L, "Ice cream", 60, "frozen", NOON.plusSeconds(3600));

        input.send(new GenericMessage<>(json.writeValueAsBytes(offer)), "offer-posted");

        assertThat(output.receive(500, "offer-matched")).isNull();
        assertThat(matches(104L)).isEqualTo(0);
        assertThat(offers(104L)).isEqualTo(1);
    }

    int matches(long offerId) {
        return jdbc.sql("SELECT count(*) FROM offer_match WHERE offer_id = :id").param("id", offerId).query(Integer.class).single();
    }

    int offers(long offerId) {
        return jdbc.sql("SELECT count(*) FROM offer WHERE offer_id = :id").param("id", offerId).query(Integer.class).single();
    }

    static OfferPosted offer(long id, String title, int quantity, String category, Instant goodUntil) {
        return new OfferPosted(UUID.randomUUID(), id, title, quantity, category, goodUntil, "david");
    }
}
