package fsa.ddd.bank.infrastructure.persistence.h2;

import fsa.ddd.bank.domain.AccountBalanceChangedEvent;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountBalanceChangedMessage(
        String eventId,
        String accountId,
        String eventType,
        BigDecimal delta,
        BigDecimal currentBalance,
        long version,
        Instant occurredAt
) {
    public static AccountBalanceChangedMessage from(AccountBalanceChangedEvent event) {
        return new AccountBalanceChangedMessage(
                event.eventId().value(),
                event.accountId(),
                event.eventType(),
                event.delta(),
                event.currentBalance(),
                event.version(),
                event.occurredAt()
        );
    }
}
