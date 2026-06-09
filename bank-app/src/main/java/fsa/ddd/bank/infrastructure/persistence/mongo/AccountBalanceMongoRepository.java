package fsa.ddd.bank.infrastructure.persistence.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface AccountBalanceMongoRepository extends MongoRepository<AccountBalanceDocument, String> {
}
