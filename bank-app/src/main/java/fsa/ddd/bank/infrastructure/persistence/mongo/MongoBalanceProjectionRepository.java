package fsa.ddd.bank.infrastructure.persistence.mongo;

import fsa.ddd.bank.application.port.in.BalanceView;
import fsa.ddd.bank.application.port.out.BalanceProjectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MongoBalanceProjectionRepository implements BalanceProjectionRepository {
    private final AccountBalanceMongoRepository repository;

    @Override
    public Optional<BalanceView> findByAccountId(String accountId) {
        return repository.findById(accountId)
                .map(document -> new BalanceView(
                        document.getAccountId(),
                        document.getBalance(),
                        document.getVersion(),
                        BalanceView.Consistency.PROJECTION
                ));
    }
}
