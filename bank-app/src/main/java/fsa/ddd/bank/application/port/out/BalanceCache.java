package fsa.ddd.bank.application.port.out;

import fsa.ddd.bank.application.port.in.BalanceView;

import java.math.BigDecimal;
import java.util.Optional;

public interface BalanceCache {
    Optional<BalanceView> find(String accountId);

    void putWriteSideBalance(String accountId, BigDecimal balance, long version);

    void putProjectionBalance(String accountId, BigDecimal balance, long version);
}
