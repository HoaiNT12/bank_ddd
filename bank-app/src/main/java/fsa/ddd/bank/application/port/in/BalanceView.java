package fsa.ddd.bank.application.port.in;

import java.math.BigDecimal;

public record BalanceView(String accountId, BigDecimal balance, long version, Consistency consistency) {
    public enum Consistency {
        PROJECTION,
        WRITE_SIDE_CACHE
    }
}
