package fsa.ddd.bank.application.port.in;

import java.math.BigDecimal;

public interface AccountCommandUseCase {
    AccountCommandResult openAccount();

    AccountCommandResult deposit(String accountId, BigDecimal amount);

    AccountCommandResult withdraw(String accountId, BigDecimal amount);
}
