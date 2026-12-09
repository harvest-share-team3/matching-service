package com.example.matchingservice.matching;

import java.util.List;

public class BroadcastStrategy implements MatchingStrategy {

    @Override
    public List<Shelter> choose(OfferPosted offer, List<Shelter> eligible) {
        return eligible;
    }
}
