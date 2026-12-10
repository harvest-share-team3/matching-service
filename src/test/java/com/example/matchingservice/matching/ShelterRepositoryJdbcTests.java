package com.example.matchingservice.matching;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@DataJdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class ShelterRepositoryJdbcTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17");

    @Autowired
    ShelterRepository repository;

    static final LocalTime NOON = LocalTime.of(12, 0);
    static final LocalTime NIGHT = LocalTime.of(3, 0);

    @Test
    void whenSmallAmbientOfferAtNoonThenEveryShelterSmallestFirst() {
        assertThat(repository.eligible("bakery", 10, NOON))
                .extracting(Shelter::name)
                .containsExactly("Riverside Shelter", "Campus Food Bank", "Downtown Kitchen", "Northside Pantry");
    }

    @Test
    void whenQuantityExceedsCapacityThenShelterLeftOut() {
        assertThat(repository.eligible("bakery", 20, NOON))
                .extracting(Shelter::name)
                .containsExactly("Downtown Kitchen", "Northside Pantry");
    }

    @Test
    void whenShelterClosedThenLeftOut() {
        assertThat(repository.eligible("bakery", 10, NIGHT))
                .extracting(Shelter::name)
                .containsExactly("Riverside Shelter", "Northside Pantry");
    }

    @Test
    void whenChilledFoodThenAmbientShelterLeftOut() {
        assertThat(repository.eligible("cooked", 5, NOON))
                .extracting(Shelter::name)
                .containsExactly("Riverside Shelter", "Downtown Kitchen", "Northside Pantry");
    }

    @Test
    void whenShelterRestrictsCategoryThenLeftOut() {
        assertThat(repository.eligible("dairy", 5, NOON))
                .extracting(Shelter::name)
                .containsExactly("Downtown Kitchen", "Northside Pantry");
        assertThat(repository.eligible("meat", 5, NOON))
                .extracting(Shelter::name)
                .containsExactly("Riverside Shelter", "Northside Pantry");
    }

    @Test
    void whenFrozenFoodThenOnlyFreezerShelter() {
        assertThat(repository.eligible("frozen", 5, NOON))
                .extracting(Shelter::name)
                .containsExactly("Northside Pantry");
    }

    @Test
    void whenUnknownCategoryThenTreatedAsAmbient() {
        assertThat(repository.eligible("snacks", 5, NOON)).hasSize(4);
    }

    @Test
    void whenNothingFitsThenEmpty() {
        assertThat(repository.eligible("frozen", 60, NOON)).isEmpty();
    }

    @Test
    void whenAccountKnownThenShelterFound() {
        assertThat(repository.findByAccount("downtown")).map(Shelter::name).contains("Downtown Kitchen");
        assertThat(repository.findByAccount("nobody")).isEmpty();
    }

    @Test
    void whenShelterCanStoreAndDoesNotRestrictThenAccepts() {
        assertThat(repository.accepts(2L, "bakery")).isTrue();
        assertThat(repository.accepts(2L, "dairy")).isTrue();
    }

    @Test
    void whenShelterRestrictsOrCannotStoreThenRejects() {
        assertThat(repository.accepts(2L, "meat")).isFalse();
        assertThat(repository.accepts(3L, "dairy")).isFalse();
        assertThat(repository.accepts(2L, "frozen")).isFalse();
    }
}
