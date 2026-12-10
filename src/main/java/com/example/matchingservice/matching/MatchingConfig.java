package com.example.matchingservice.matching;

import java.time.Clock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MatchingConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    MatchingStrategy matchingStrategy(@Value("${matching.strategy}") String strategy) {
        return switch (strategy) {
            case "broadcast" -> new BroadcastStrategy();
            case "best-fit" -> new BestFitStrategy();
            default -> throw new IllegalArgumentException("Unknown matching strategy " + strategy);
        };
    }
}
