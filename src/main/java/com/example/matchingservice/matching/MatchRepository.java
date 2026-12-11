package com.example.matchingservice.matching;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class MatchRepository {

    private final JdbcClient jdbc;

    public MatchRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public boolean firstTime(UUID eventId) {
        return jdbc.sql("INSERT INTO processed_event (event_id) VALUES (:id) ON CONFLICT DO NOTHING")
                .param("id", eventId)
                .update() == 1;
    }

    public void saveOffer(OfferPosted offer) {
        jdbc.sql("""
                INSERT INTO offer (offer_id, title, quantity, category, good_until, donor)
                VALUES (:offerId, :title, :quantity, :category, :goodUntil, :donor)
                ON CONFLICT DO NOTHING
                """)
                .param("offerId", offer.offerId())
                .param("title", offer.title())
                .param("quantity", offer.quantity())
                .param("category", offer.category())
                .param("goodUntil", java.sql.Timestamp.from(offer.goodUntil()))
                .param("donor", offer.donor())
                .update();
    }

    public void saveMatch(long offerId, long shelterId) {
        jdbc.sql("INSERT INTO offer_match (offer_id, shelter_id) VALUES (:offerId, :shelterId) ON CONFLICT DO NOTHING")
                .param("offerId", offerId)
                .param("shelterId", shelterId)
                .update();
    }

    public Optional<OfferMatches> find(long offerId) {
        var shelters = shelters(offerId);
        return jdbc.sql("SELECT offer_id, title, quantity, category, good_until FROM offer WHERE offer_id = :offerId")
                .param("offerId", offerId)
                .query((rs, row) -> new OfferMatches(
                        rs.getLong("offer_id"),
                        rs.getString("title"),
                        rs.getInt("quantity"),
                        rs.getString("category"),
                        rs.getTimestamp("good_until").toInstant(),
                        shelters))
                .optional();
    }

    private List<OfferMatches.MatchedShelter> shelters(long offerId) {
        return jdbc.sql("""
                SELECT s.id, s.name
                FROM offer_match m JOIN shelter s ON s.id = m.shelter_id
                WHERE m.offer_id = :offerId
                ORDER BY m.id
                """)
                .param("offerId", offerId)
                .query((rs, row) -> new OfferMatches.MatchedShelter(rs.getLong("id"), rs.getString("name")))
                .list();
    }
}
