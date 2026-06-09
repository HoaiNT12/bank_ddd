package fsa.ddd.bank.infrastructure.persistence.mongo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document("processed_events")
public class ProcessedEventDocument {
    @Id
    private String eventId;
    private String accountId;
    private Instant processedAt;
}
