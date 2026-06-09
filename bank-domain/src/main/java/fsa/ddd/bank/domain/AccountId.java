package fsa.ddd.bank.domain;

import java.util.UUID;

public record AccountId(String value) {
    public AccountId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Account id is required");
        }
    }

    public static AccountId newId() {
        return new AccountId(UUID.randomUUID().toString());
    }
}
