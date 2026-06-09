package fsa.ddd.bank.application.service;

import fsa.ddd.bank.application.port.in.AccountCommandResult;
import fsa.ddd.bank.application.port.in.AccountCommandUseCase;
import fsa.ddd.bank.application.port.out.AccountRepository;
import fsa.ddd.bank.application.port.out.BalanceCache;
import fsa.ddd.bank.application.port.out.DomainEventPublisher;
import fsa.ddd.bank.domain.Account;
import fsa.ddd.bank.domain.AccountId;
import fsa.ddd.bank.domain.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AccountCommandService implements AccountCommandUseCase {
    private final AccountRepository accountRepository;
    private final DomainEventPublisher eventPublisher;
    private final BalanceCache balanceCache;

    @Override
    @Transactional
    public AccountCommandResult openAccount() {
        Account account = Account.open(AccountId.newId());
        return saveAndPublish(account);
    }

    @Override
    @Transactional
    public AccountCommandResult deposit(String accountId, BigDecimal amount) {
        Account account = load(accountId);
        account.deposit(Money.of(amount));
        return saveAndPublish(account);
    }

    @Override
    @Transactional
    public AccountCommandResult withdraw(String accountId, BigDecimal amount) {
        Account account = load(accountId);
        account.withdraw(Money.of(amount));
        return saveAndPublish(account);
    }

    private Account load(String accountId) {
        return accountRepository.findById(new AccountId(accountId))
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    private AccountCommandResult saveAndPublish(Account account) {
        accountRepository.save(account);
        account.pullDomainEvents().forEach(eventPublisher::publish);
        balanceCache.putWriteSideBalance(account.getId().value(), account.getBalance().amount(), account.getVersion());
        return new AccountCommandResult(account.getId().value(), account.getBalance().amount(), account.getVersion());
    }
}
