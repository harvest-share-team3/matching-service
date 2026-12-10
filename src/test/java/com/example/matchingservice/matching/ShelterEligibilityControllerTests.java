package com.example.matchingservice.matching;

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

@WebMvcTest(ShelterEligibilityController.class)
@Import(SecurityConfig.class)
class ShelterEligibilityControllerTests {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    MatchingService service;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void whenShelterAcceptsCategoryThen200Eligible() throws Exception {
        given(service.eligibility("downtown", "bakery")).willReturn(new Eligibility("downtown", "bakery", true));

        mockMvc.perform(get("/shelters/downtown/eligibility").param("category", "bakery").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shelter").value("downtown"))
                .andExpect(jsonPath("$.category").value("bakery"))
                .andExpect(jsonPath("$.eligible").value(true));
    }

    @Test
    void whenShelterRestrictsCategoryThen200NotEligible() throws Exception {
        given(service.eligibility("downtown", "meat")).willReturn(new Eligibility("downtown", "meat", false));

        mockMvc.perform(get("/shelters/downtown/eligibility").param("category", "meat").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(false));
    }

    @Test
    void whenUnknownShelterThen404ProblemDetail() throws Exception {
        given(service.eligibility("nobody", "bakery")).willThrow(new ShelterNotFoundException("nobody"));

        mockMvc.perform(get("/shelters/nobody/eligibility").param("category", "bakery").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.detail").value("Shelter nobody was not found"));
    }

    @Test
    void whenUnauthenticatedThen401() throws Exception {
        mockMvc.perform(get("/shelters/downtown/eligibility").param("category", "bakery"))
                .andExpect(status().isUnauthorized());
    }
}
