package fsa.ddd.bank.application.port.out;

import fsa.ddd.bank.domain.DomainEvent;

public interface DomainEventPublisher {
    void publish(DomainEvent event);
}
