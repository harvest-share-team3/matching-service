package com.example.matchingservice.matching;

import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class MatchingEventPublisher {

    private final StreamBridge streamBridge;

    MatchingEventPublisher(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void on(OfferMatched event) {
        streamBridge.send("offerMatched-out-0", event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void on(NotificationRequested event) {
        streamBridge.send("notificationRequested-out-0", event);
    }
}
