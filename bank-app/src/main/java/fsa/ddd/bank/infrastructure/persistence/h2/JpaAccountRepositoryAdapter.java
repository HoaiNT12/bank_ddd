package fsa.ddd.bank.infrastructure.persistence.h2;

import fsa.ddd.bank.application.port.out.AccountRepository;
import fsa.ddd.bank.domain.Account;
import fsa.ddd.bank.domain.AccountId;
import fsa.ddd.bank.domain.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JpaAccountRepositoryAdapter implements AccountRepository {
    private final SpringDataJpaAccountRepository repository;

    @Override
    public Optional<Account> findById(AccountId accountId) {
        return repository.findById(accountId.value()).map(this::toDomain);
    }

    @Override
    public void save(Account account) {
        repository.save(toEntity(account));
    }

    private Account toDomain(AccountEntity entity) {
        return Account.rehydrate(
                new AccountId(entity.getId()),
                Money.of(entity.getBalance()),
                entity.getVersion()
        );
    }

    private AccountEntity toEntity(Account account) {
        return new AccountEntity(
                account.getId().value(),
                account.getBalance().amount(),
                account.getVersion()
        );
    }
}
