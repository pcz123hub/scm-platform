package com.scm.purchaseorder.handler;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class IdempotentHandler {

    private final StringRedisTemplate redisTemplate;

    private static final String KEY_PREFIX = "idempotent:";

    public boolean tryAcquire(String businessId) {
        String key = KEY_PREFIX + businessId;
        Boolean success = redisTemplate.opsForValue().setIfAbsent(key, "1", Duration.ofMinutes(30));
        return Boolean.TRUE.equals(success);
    }

    public void release(String businessId) {
        redisTemplate.delete(KEY_PREFIX + businessId);
    }
}
