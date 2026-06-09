package fsa.ddd.bank.application.service;

import lombok.Getter;

@Getter
public class AccountNotFoundException extends RuntimeException {
    private final String accountId;

    public AccountNotFoundException(String accountId) {
        super("Account not found");
        this.accountId = accountId;
    }
}
