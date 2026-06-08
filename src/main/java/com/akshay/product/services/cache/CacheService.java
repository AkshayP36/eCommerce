package com.akshay.product.services.cache;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;

@Slf4j
@Service
public class CacheService {

    private RedisTemplate<String, Object> redisTemplate;
    private MeterRegistry meterRegistry;

    private Counter cacheHitCounter;
    private Counter cacheMissCounter;

    public CacheService(RedisTemplate<String, Object> redisTemplate, MeterRegistry meterRegistry) {
        this.redisTemplate = redisTemplate;
        this.meterRegistry = meterRegistry;
    }

    public <T> T get(String key, Class<T> type, String cacheType) {
        Object value = redisTemplate.opsForValue().get(key);

        if (value != null) {
            log.info("CACHE HIT key={}", key);
            try {
                meterRegistry
                        .counter("cache.hit", "type", cacheType)
                        .increment();
                return type.cast(value);
            } catch (ClassCastException e) {
                log.error("Cache type mismatch key={}", key);
                return null;
            }
        }

        log.info("CACHE MISS key={}", key);
        meterRegistry.counter("cache.miss", "type", cacheType).increment();
        return null;
    }

    public void set(String key, Object value, Duration ttl) {
        log.info("CACHE SET key={}", key);
        redisTemplate.opsForValue().set(key, value, ttl);
    }

    public void delete(String key) {
        log.info("CACHE DELETE key={}", key);
        redisTemplate.delete(key);
    }

    public void deleteByPattern(String pattern) {
        Set<String> key = redisTemplate.keys(pattern);
        if (key != null && !key.isEmpty()) {
            redisTemplate.delete(key);
            log.info("CACHE DELETE pattern={} keysDeleted={}", pattern, key.size());
        }
    }

    public boolean acquireLock(String lockKey, Duration ttl){
        Boolean success = redisTemplate.opsForValue().setIfAbsent(lockKey, "LOCKED", ttl);
        return Boolean.TRUE.equals(success);
    }
    public void releaseLock(String lockKey){
        redisTemplate.delete(lockKey);
    }

    public Long incrementRequestCount(String key, Duration ttl) {

        Long count = redisTemplate.opsForValue().increment(key);

        if (count != null && count == 1) {
            redisTemplate.expire(key, ttl);
        }

        return count;
    }
}
