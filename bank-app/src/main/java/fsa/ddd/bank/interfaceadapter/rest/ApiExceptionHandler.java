package fsa.ddd.bank.interfaceadapter.rest;

import fsa.ddd.bank.application.service.AccountNotFoundException;
import fsa.ddd.bank.domain.InsufficientBalanceException;
import fsa.ddd.bank.domain.InvalidMoneyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.math.BigDecimal;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(AccountNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ErrorResponse accountNotFound(AccountNotFoundException exception) {
        return new ErrorResponse("ACCOUNT_NOT_FOUND", exception.getMessage(), exception.getAccountId(), null, null);
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    ErrorResponse insufficientBalance(InsufficientBalanceException exception) {
        return new ErrorResponse(
                "INSUFFICIENT_BALANCE",
                exception.getMessage(),
                exception.getAccountId(),
                exception.getCurrentBalance(),
                exception.getRequestedAmount()
        );
    }

    @ExceptionHandler({InvalidMoneyException.class, MethodArgumentNotValidException.class, IllegalArgumentException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse badRequest(Exception exception) {
        return new ErrorResponse("BAD_REQUEST", exception.getMessage(), null, null, null);
    }

    public record ErrorResponse(
            String code,
            String message,
            String accountId,
            BigDecimal currentBalance,
            BigDecimal requestedAmount
    ) {
    }
}
