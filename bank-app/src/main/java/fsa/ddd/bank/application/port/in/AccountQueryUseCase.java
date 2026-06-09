package fsa.ddd.bank.application.port.in;

public interface AccountQueryUseCase {
    BalanceView getBalance(String accountId);
}
