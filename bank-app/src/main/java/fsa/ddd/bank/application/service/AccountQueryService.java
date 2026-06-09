package fsa.ddd.bank.application.service;

import fsa.ddd.bank.application.port.in.AccountQueryUseCase;
import fsa.ddd.bank.application.port.in.BalanceView;
import fsa.ddd.bank.application.port.out.BalanceCache;
import fsa.ddd.bank.application.port.out.BalanceProjectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountQueryService implements AccountQueryUseCase {
    private final BalanceCache balanceCache;
    private final BalanceProjectionRepository projectionRepository;

    @Override
    public BalanceView getBalance(String accountId) {
        return balanceCache.find(accountId)
                .or(() -> projectionRepository.findByAccountId(accountId))
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}
