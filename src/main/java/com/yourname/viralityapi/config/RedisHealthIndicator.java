package com.yourname.viralityapi.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component("redisHealthIndicator")
@RequiredArgsConstructor
public class RedisHealthIndicator implements HealthIndicator {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public Health health() {
        try {
            String pingResponse = Objects.requireNonNull(redisTemplate.getConnectionFactory()).getConnection().ping();
            if ("PONG".equalsIgnoreCase(pingResponse)) {
                return Health.up().withDetail("Redis", "Available").build();
            }
            return Health.down().withDetail("Redis", pingResponse).build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }
}
