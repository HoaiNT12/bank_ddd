package fsa.ddd.bank.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class Account {
    private final AccountId id;
    private Money balance;
    private long version;
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    public static Account open(AccountId id) {
        Account account = new Account(id);
        account.balance = Money.zero();
        account.version = 0L;
        account.recordBalanceChanged("ACCOUNT_OPENED", BigDecimal.ZERO);
        return account;
    }

    public static Account rehydrate(AccountId id, Money balance, long version) {
        Account account = new Account(id);
        account.balance = balance;
        account.version = version;
        return account;
    }

    public void deposit(Money amount) {
        requirePositive(amount);
        balance = balance.add(amount);
        version++;
        recordBalanceChanged("MONEY_DEPOSITED", amount.amount());
    }

    public void withdraw(Money amount) {
        requirePositive(amount);
        if (balance.isLessThan(amount)) {
            throw new InsufficientBalanceException(id.value(), balance.amount(), amount.amount());
        }
        balance = balance.subtract(amount);
        version++;
        recordBalanceChanged("MONEY_WITHDRAWN", amount.amount().negate());
    }

    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }

    private void requirePositive(Money amount) {
        if (!amount.isPositive()) {
            throw new InvalidMoneyException("Amount must be greater than zero");
        }
    }

    private void recordBalanceChanged(String type, BigDecimal delta) {
        domainEvents.add(new AccountBalanceChangedEvent(
                EventId.newId(),
                id.value(),
                type,
                delta,
                balance.amount(),
                version,
                Instant.now()
        ));
    }
}
