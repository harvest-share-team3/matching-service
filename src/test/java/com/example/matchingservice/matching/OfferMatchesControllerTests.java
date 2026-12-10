package com.example.matchingservice.matching;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.matchingservice.config.SecurityConfig;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OfferMatchesController.class)
@Import(SecurityConfig.class)
class OfferMatchesControllerTests {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    MatchingService service;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void whenGetMatchesAuthenticatedThen200WithShelters() throws Exception {
        given(service.matches(42L)).willReturn(new OfferMatches(42L, "Bread", 20, "bakery",
                Instant.parse("2026-12-20T21:00:00Z"), List.of(new OfferMatches.MatchedShelter(2L, "Downtown Kitchen"))));

        mockMvc.perform(get("/offers/42").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.offerId").value(42))
                .andExpect(jsonPath("$.shelters[0].name").value("Downtown Kitchen"));
    }

    @Test
    void whenGetUnknownOfferThen404ProblemDetail() throws Exception {
        given(service.matches(7L)).willThrow(new OfferNotFoundException(7L));

        mockMvc.perform(get("/offers/7").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.detail").value("Offer 7 was not found"));
    }

    @Test
    void whenGetMatchesUnauthenticatedThen401() throws Exception {
        mockMvc.perform(get("/offers/42"))
                .andExpect(status().isUnauthorized());
    }
}
