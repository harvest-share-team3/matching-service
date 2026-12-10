package com.example.matchingservice.matching;

public class OfferNotFoundException extends RuntimeException {

    public OfferNotFoundException(long offerId) {
        super("Offer " + offerId + " was not found");
    }
}
