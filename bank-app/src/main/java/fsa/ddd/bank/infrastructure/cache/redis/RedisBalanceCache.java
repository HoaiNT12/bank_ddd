package fsa.ddd.bank.infrastructure.cache.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fsa.ddd.bank.application.port.in.BalanceView;
import fsa.ddd.bank.application.port.out.BalanceCache;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RedisBalanceCache implements BalanceCache {
    private static final String PREFIX = "bank:balance:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${bank.redis.write-side-ttl-seconds:30}")
    private long writeSideTtlSeconds;

    @Value("${bank.redis.projection-ttl-seconds:300}")
    private long projectionTtlSeconds;

    @Override
    public Optional<BalanceView> find(String accountId) {
        String value = redisTemplate.opsForValue().get(key(accountId));
        if (value == null) {
            return Optional.empty();
        }
        try {
            CachedBalance cachedBalance = objectMapper.readValue(value, CachedBalance.class);
            return Optional.of(cachedBalance.toView());
        } catch (JsonProcessingException exception) {
            redisTemplate.delete(key(accountId));
            return Optional.empty();
        }
    }

    @Override
    public void putWriteSideBalance(String accountId, BigDecimal balance, long version) {
        put(new CachedBalance(accountId, balance, version, BalanceView.Consistency.WRITE_SIDE_CACHE), writeSideTtlSeconds);
    }

    @Override
    public void putProjectionBalance(String accountId, BigDecimal balance, long version) {
        put(new CachedBalance(accountId, balance, version, BalanceView.Consistency.PROJECTION), projectionTtlSeconds);
    }

    private void put(CachedBalance cachedBalance, long ttlSeconds) {
        try {
            redisTemplate.opsForValue().set(
                    key(cachedBalance.accountId()),
                    objectMapper.writeValueAsString(cachedBalance),
                    Duration.ofSeconds(ttlSeconds)
            );
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Cannot cache balance", exception);
        }
    }

    private String key(String accountId) {
        return PREFIX + accountId;
    }

    public record CachedBalance(String accountId, BigDecimal balance, long version, BalanceView.Consistency consistency) {
        BalanceView toView() {
            return new BalanceView(accountId, balance, version, consistency);
        }
    }
}
