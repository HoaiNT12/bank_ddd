package fsa.ddd.bank.domain;

import java.time.Instant;

public interface DomainEvent {
    EventId eventId();

    String accountId();

    String eventType();

    long version();

    Instant occurredAt();
}
