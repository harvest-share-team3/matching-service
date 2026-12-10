package com.example.matchingservice.matching;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

public interface ShelterRepository extends CrudRepository<Shelter, Long> {

    @Query("""
            SELECT s.*
            FROM shelter s
            WHERE s.capacity >= :quantity
              AND :time >= s.opens_at AND :time < s.closes_at
              AND CASE s.storage WHEN 'FROZEN' THEN 2 WHEN 'CHILLED' THEN 1 ELSE 0 END >=
                  COALESCE((SELECT CASE c.storage WHEN 'FROZEN' THEN 2 WHEN 'CHILLED' THEN 1 ELSE 0 END
                            FROM food_category c WHERE c.category = :category), 0)
              AND NOT EXISTS (SELECT 1 FROM shelter_restriction r
                              WHERE r.shelter_id = s.id AND r.category = :category)
            ORDER BY s.capacity, s.id
            """)
    List<Shelter> eligible(String category, int quantity, LocalTime time);

    Optional<Shelter> findByAccount(String account);

    @Query("""
            SELECT CASE s.storage WHEN 'FROZEN' THEN 2 WHEN 'CHILLED' THEN 1 ELSE 0 END >=
                   COALESCE((SELECT CASE c.storage WHEN 'FROZEN' THEN 2 WHEN 'CHILLED' THEN 1 ELSE 0 END
                             FROM food_category c WHERE c.category = :category), 0)
               AND NOT EXISTS (SELECT 1 FROM shelter_restriction r
                               WHERE r.shelter_id = s.id AND r.category = :category)
            FROM shelter s
            WHERE s.id = :shelterId
            """)
    boolean accepts(long shelterId, String category);
}
