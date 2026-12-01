package com.apisentinel.api_sentinel.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class LoginAttemptService {

    private static final String PREFIX = "login_attempts:";
    private static final int MAX_ATTEMPTS = 5;
    private static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    private final StringRedisTemplate redisTemplate;

    public LoginAttemptService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isBlocked(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        try {
            String value = redisTemplate.opsForValue().get(key(email));
            return value != null && Integer.parseInt(value) >= MAX_ATTEMPTS;
        } catch (Exception ex) {
            return false;
        }
    }

    public void recordFailedAttempt(String email) {
        if (email == null || email.isBlank()) {
            return;
        }
        try {
            String redisKey = key(email);
            Long attempts = redisTemplate.opsForValue().increment(redisKey);
            if (attempts != null && attempts == 1L) {
                redisTemplate.expire(redisKey, LOCK_DURATION);
            }
        } catch (Exception ignored) {
            // Do not break login flow if Redis is temporarily unavailable
        }
    }

    public void resetAttempts(String email) {
        if (email == null || email.isBlank()) {
            return;
        }
        try {
            redisTemplate.delete(key(email));
        } catch (Exception ignored) {
        }
    }

    private String key(String email) {
        return PREFIX + email.trim().toLowerCase();
    }
}
