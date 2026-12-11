package com.example.matchingservice.matching;

import java.util.function.Consumer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventConsumers {

    @Bean
    Consumer<OfferPosted> offerPosted(MatchingService service) {
        return offer -> service.match(offer);
    }
}
