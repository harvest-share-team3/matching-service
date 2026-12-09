package com.example.matchingservice.matching;

import java.time.LocalTime;

import org.springframework.data.annotation.Id;

public record Shelter(
        @Id Long id,
        String name,
        String account,
        LocalTime opensAt,
        LocalTime closesAt,
        int capacity,
        Storage storage) {
}
