package com.scm.purchaseorder.handler;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class OrderNoGenerator {

    private final StringRedisTemplate redisTemplate;

    private static final String KEY_PREFIX = "order:no:";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    public String generate() {
        String date = LocalDate.now().format(DATE_FMT);
        String key = KEY_PREFIX + date;
        Long seq = redisTemplate.opsForValue().increment(key);
        if (seq != null && seq == 1) {
            redisTemplate.expire(key, Duration.ofDays(2));
        }
        return String.format("PO%s%06d", date, seq);
    }
}
