package fsa.ddd.bank.interfaceadapter.rest;

import fsa.ddd.bank.application.port.in.AccountCommandResult;
import fsa.ddd.bank.application.port.in.AccountCommandUseCase;
import fsa.ddd.bank.application.port.in.AccountQueryUseCase;
import fsa.ddd.bank.application.port.in.BalanceView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountCommandUseCase commandUseCase;
    private final AccountQueryUseCase queryUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountCommandResult openAccount() {
        return commandUseCase.openAccount();
    }

    @PostMapping("/{accountId}/deposit")
    public AccountCommandResult deposit(@PathVariable String accountId, @Valid @RequestBody MoneyRequest request) {
        return commandUseCase.deposit(accountId, request.amount());
    }

    @PostMapping("/{accountId}/withdraw")
    public AccountCommandResult withdraw(@PathVariable String accountId, @Valid @RequestBody MoneyRequest request) {
        return commandUseCase.withdraw(accountId, request.amount());
    }

    @GetMapping("/{accountId}/balance")
    public BalanceView balance(@PathVariable String accountId) {
        return queryUseCase.getBalance(accountId);
    }

    public record MoneyRequest(
            @NotNull
            @DecimalMin(value = "0.01")
            BigDecimal amount
    ) {
    }
}
