package com.apisentinel.api_sentinel.service;

import com.apisentinel.api_sentinel.service.RateLimitingService.RateLimitResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RateLimitingServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    private RateLimitingService rateLimitingService;

    @BeforeEach
    void setUp() {
        rateLimitingService = new RateLimitingService(redisTemplate);
        ReflectionTestUtils.setField(rateLimitingService, "capacity", 10L);
        ReflectionTestUtils.setField(rateLimitingService, "refillTokens", 10L);
        ReflectionTestUtils.setField(rateLimitingService, "refillDurationSeconds", 60L);
    }

    @Test
    @SuppressWarnings("unchecked")
    void tryConsume_whenTokenAvailable_returnsAllowed() {
        when(redisTemplate.execute(any(RedisScript.class), anyList(),
                any(), any(), any(), any()))
                .thenReturn(List.of(1L, 9L, 6L));

        RateLimitResult result = rateLimitingService.tryConsume(1L);

        assertTrue(result.allowed());
        assertEquals(10L, result.limit());
        assertEquals(9L, result.remaining());
    }

    @Test
    @SuppressWarnings("unchecked")
    void tryConsume_whenBucketEmpty_returnsRateLimited() {
        when(redisTemplate.execute(any(RedisScript.class), anyList(),
                any(), any(), any(), any()))
                .thenReturn(List.of(0L, 0L, 6L));

        RateLimitResult result = rateLimitingService.tryConsume(1L);

        assertFalse(result.allowed());
        assertEquals(0L, result.remaining());
        assertEquals(6L, result.resetAfterSeconds());
    }
}
