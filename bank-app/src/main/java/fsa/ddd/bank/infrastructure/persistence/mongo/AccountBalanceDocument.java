package fsa.ddd.bank.infrastructure.persistence.mongo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document("account_balances")
public class AccountBalanceDocument {
    @Id
    private String accountId;
    private BigDecimal balance;
    private long version;
    private Instant updatedAt;
}
