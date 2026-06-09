package fsa.ddd.bank.infrastructure.messaging.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fsa.ddd.bank.application.port.out.BalanceCache;
import fsa.ddd.bank.infrastructure.persistence.h2.AccountBalanceChangedMessage;
import fsa.ddd.bank.infrastructure.persistence.mongo.AccountBalanceDocument;
import fsa.ddd.bank.infrastructure.persistence.mongo.AccountBalanceMongoRepository;
import fsa.ddd.bank.infrastructure.persistence.mongo.ProcessedEventDocument;
import fsa.ddd.bank.infrastructure.persistence.mongo.ProcessedEventMongoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountBalanceProjectionConsumer {
    private final ObjectMapper objectMapper;
    private final AccountBalanceMongoRepository balanceRepository;
    private final ProcessedEventMongoRepository processedEventRepository;
    private final BalanceCache balanceCache;

    @KafkaListener(
            topics = "${bank.kafka.account-events-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(String payload) throws JsonProcessingException {
        AccountBalanceChangedMessage event = objectMapper.readValue(payload, AccountBalanceChangedMessage.class);
        if (processedEventRepository.existsById(event.eventId())) {
            log.info("Skip duplicated event {}", event.eventId());
            return;
        }

        boolean applied = balanceRepository.findById(event.accountId())
                .map(current -> {
                    if (current.getVersion() > event.version()) {
                        log.info(
                                "Skip out-of-order event {} for account {}. currentVersion={}, eventVersion={}",
                                event.eventId(),
                                event.accountId(),
                                current.getVersion(),
                                event.version()
                        );
                        return false;
                    }
                    balanceRepository.save(new AccountBalanceDocument(
                            event.accountId(),
                            event.currentBalance(),
                            event.version(),
                            Instant.now()
                    ));
                    return true;
                })
                .orElseGet(() -> {
                    balanceRepository.save(new AccountBalanceDocument(
                            event.accountId(),
                            event.currentBalance(),
                            event.version(),
                            Instant.now()
                    ));
                    return true;
                });

        processedEventRepository.save(new ProcessedEventDocument(event.eventId(), event.accountId(), Instant.now()));
        if (applied) {
            balanceCache.putProjectionBalance(event.accountId(), event.currentBalance(), event.version());
        }
    }
}
