package fsa.ddd.bank.application.port.out;

import fsa.ddd.bank.application.port.in.BalanceView;

import java.util.Optional;

public interface BalanceProjectionRepository {
    Optional<BalanceView> findByAccountId(String accountId);
}
