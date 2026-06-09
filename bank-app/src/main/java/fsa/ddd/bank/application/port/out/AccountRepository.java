package fsa.ddd.bank.application.port.out;

import fsa.ddd.bank.domain.Account;
import fsa.ddd.bank.domain.AccountId;

import java.util.Optional;

public interface AccountRepository {
    Optional<Account> findById(AccountId accountId);

    void save(Account account);
}
