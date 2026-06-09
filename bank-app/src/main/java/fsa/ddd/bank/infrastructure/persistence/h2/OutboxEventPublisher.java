package fsa.ddd.bank.infrastructure.persistence.h2;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fsa.ddd.bank.application.port.out.DomainEventPublisher;
import fsa.ddd.bank.domain.AccountBalanceChangedEvent;
import fsa.ddd.bank.domain.DomainEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxEventPublisher implements DomainEventPublisher {
    private final SpringDataJpaOutboxEventRepository repository;
    private final ObjectMapper objectMapper;

    @Override
    public void publish(DomainEvent event) {
        if (event instanceof AccountBalanceChangedEvent accountEvent) {
            repository.save(new OutboxEventEntity(
                    accountEvent.eventId().value(),
                    accountEvent.accountId(),
                    accountEvent.eventType(),
                    toJson(accountEvent),
                    accountEvent.occurredAt(),
                    null,
                    0,
                    null
            ));
            return;
        }
        throw new IllegalArgumentException("Unsupported event type: " + event.getClass().getName());
    }

    private String toJson(AccountBalanceChangedEvent event) {
        try {
            return objectMapper.writeValueAsString(AccountBalanceChangedMessage.from(event));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Cannot serialize event", exception);
        }
    }
}
