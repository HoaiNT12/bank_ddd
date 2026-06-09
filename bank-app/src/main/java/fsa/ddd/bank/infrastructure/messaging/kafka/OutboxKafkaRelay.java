package fsa.ddd.bank.infrastructure.messaging.kafka;

import fsa.ddd.bank.infrastructure.persistence.h2.OutboxEventEntity;
import fsa.ddd.bank.infrastructure.persistence.h2.SpringDataJpaOutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxKafkaRelay {
    private final SpringDataJpaOutboxEventRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${bank.kafka.account-events-topic}")
    private String topic;

    @Scheduled(fixedDelayString = "${bank.outbox.publish-delay-ms:1000}")
    public void publishPendingEvents() {
        List<OutboxEventEntity> records = repository.findTop50ByPublishedAtIsNullOrderByOccurredAtAsc();

        for (OutboxEventEntity record : records) {
            try {
                kafkaTemplate.send(topic, record.getAggregateId(), record.getPayload()).get();
                record.markPublished(Instant.now());
                repository.save(record);
            } catch (Exception exception) {
                record.markFailed(exception.getMessage());
                repository.save(record);
                log.warn("Could not publish outbox event {}", record.getEventId(), exception);
            }
        }
    }
}
