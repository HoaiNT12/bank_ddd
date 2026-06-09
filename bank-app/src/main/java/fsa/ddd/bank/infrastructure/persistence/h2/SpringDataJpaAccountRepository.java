package fsa.ddd.bank.infrastructure.persistence.h2;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataJpaAccountRepository extends JpaRepository<AccountEntity, String> {
}
