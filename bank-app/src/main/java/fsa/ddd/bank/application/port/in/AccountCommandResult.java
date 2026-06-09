package fsa.ddd.bank.application.port.in;

import java.math.BigDecimal;

public record AccountCommandResult(String accountId, BigDecimal balance, long version) {
}
