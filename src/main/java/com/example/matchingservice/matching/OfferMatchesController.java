package com.example.matchingservice.matching;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("offers")
public class OfferMatchesController {

    private final MatchingService service;

    OfferMatchesController(MatchingService service) {
        this.service = service;
    }

    @GetMapping("{offerId}")
    OfferMatches matches(@PathVariable long offerId) {
        return service.matches(offerId);
    }
}
