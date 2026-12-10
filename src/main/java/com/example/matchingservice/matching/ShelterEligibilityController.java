package com.example.matchingservice.matching;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("shelters")
public class ShelterEligibilityController {

    private final MatchingService service;

    ShelterEligibilityController(MatchingService service) {
        this.service = service;
    }

    @GetMapping("{account}/eligibility")
    Eligibility eligibility(@PathVariable String account, @RequestParam String category) {
        return service.eligibility(account, category);
    }
}
