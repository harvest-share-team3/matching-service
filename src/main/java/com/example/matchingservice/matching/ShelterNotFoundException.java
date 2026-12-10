package com.example.matchingservice.matching;

public class ShelterNotFoundException extends RuntimeException {

    public ShelterNotFoundException(String account) {
        super("Shelter " + account + " was not found");
    }
}
