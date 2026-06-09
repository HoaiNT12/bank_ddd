package fsa.ddd.bank.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountBalanceChangedEvent(
        EventId eventId,
        String accountId,
        String eventType,
        BigDecimal delta,
        BigDecimal currentBalance,
        long version,
        Instant occurredAt
) implements DomainEvent {
}
