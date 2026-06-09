package fsa.ddd.bank.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {
    @Test
    void depositAndWithdrawChangeBalance() {
        Account account = Account.open(AccountId.newId());

        account.deposit(Money.of(new BigDecimal("100.00")));
        account.withdraw(Money.of(new BigDecimal("25.50")));

        assertThat(account.getBalance().amount()).isEqualByComparingTo("74.50");
        assertThat(account.getVersion()).isEqualTo(2);
    }

    @Test
    void withdrawFailsWhenBalanceIsInsufficient() {
        Account account = Account.open(AccountId.newId());

        assertThatThrownBy(() -> account.withdraw(Money.of(new BigDecimal("1.00"))))
                .isInstanceOf(InsufficientBalanceException.class);
    }
}
