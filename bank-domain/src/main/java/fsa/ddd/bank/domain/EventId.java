package fsa.ddd.bank.domain;

import java.util.UUID;

public record EventId(String value) {
    public EventId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Event id is required");
        }
    }

    public static EventId newId() {
        return new EventId(UUID.randomUUID().toString());
    }
}
