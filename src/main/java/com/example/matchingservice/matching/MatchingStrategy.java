package com.example.matchingservice.matching;

import java.util.List;

public interface MatchingStrategy {

    List<Shelter> choose(OfferPosted offer, List<Shelter> eligible);
}
