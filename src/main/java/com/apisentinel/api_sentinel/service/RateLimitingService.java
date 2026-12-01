package com.apisentinel.api_sentinel.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class RateLimitingService {

    private static final String KEY_PREFIX = "rate_limit:api_key:";

    /**
     * Atomic Redis Token Bucket Lua script.
     * KEYS[1] = bucket key
     * ARGV[1] = capacity (max tokens)
     * ARGV[2] = refillTokens (tokens added per refillDurationSeconds)
     * ARGV[3] = refillDurationSeconds
     * ARGV[4] = currentTimeMillis
     *
     * Returns [allowed (1/0), remainingTokens, resetAfterSeconds]
     */
    private static final String TOKEN_BUCKET_LUA = """
            local key = KEYS[1]
            local capacity = tonumber(ARGV[1])
            local refill_tokens = tonumber(ARGV[2])
            local refill_duration_ms = tonumber(ARGV[3]) * 1000
            local now_ms = tonumber(ARGV[4])

            local data = redis.call('HMGET', key, 'tokens', 'last_refill_ms')
            local tokens = tonumber(data[1])
            local last_refill_ms = tonumber(data[2])

            if tokens == nil or last_refill_ms == nil then
                tokens = capacity
                last_refill_ms = now_ms
            else
                local elapsed_ms = math.max(0, now_ms - last_refill_ms)
                local refill_rate_per_ms = refill_tokens / refill_duration_ms
                local added_tokens = elapsed_ms * refill_rate_per_ms
                tokens = math.min(capacity, tokens + added_tokens)
                last_refill_ms = now_ms
            end

            local allowed = 0
            if tokens >= 1 then
                tokens = tokens - 1
                allowed = 1
            end

            redis.call('HMSET', key, 'tokens', tostring(tokens), 'last_refill_ms', tostring(last_refill_ms))
            redis.call('PEXPIRE', key, refill_duration_ms * 2)

            local remaining = math.floor(tokens)
            local reset_seconds = 0
            if tokens < capacity then
                local tokens_needed = 1 - tokens
                if tokens_needed > 0 then
                    reset_seconds = math.ceil((tokens_needed * refill_duration_ms) / (refill_tokens * 1000))
                else
                    reset_seconds = math.ceil(((capacity - tokens) * refill_duration_ms) / (refill_tokens * 1000))
                end
            end

            return { allowed, remaining, reset_seconds }
            """;

    private final StringRedisTemplate redisTemplate;
    private final DefaultRedisScript<List> tokenBucketScript;

    @Value("${rate-limit.capacity:10}")
    private long capacity;

    @Value("${rate-limit.refill-tokens:10}")
    private long refillTokens;

    @Value("${rate-limit.refill-duration-seconds:60}")
    private long refillDurationSeconds;

    @SuppressWarnings("rawtypes")
    public RateLimitingService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.tokenBucketScript = new DefaultRedisScript<>();
        this.tokenBucketScript.setScriptText(TOKEN_BUCKET_LUA);
        this.tokenBucketScript.setResultType(List.class);
    }

    public RateLimitResult tryConsume(Long apiKeyId) {
        String redisKey = KEY_PREFIX + apiKeyId;
        long nowMs = System.currentTimeMillis();

        @SuppressWarnings("unchecked")
        List<Long> result = redisTemplate.execute(
                tokenBucketScript,
                Collections.singletonList(redisKey),
                String.valueOf(capacity),
                String.valueOf(refillTokens),
                String.valueOf(refillDurationSeconds),
                String.valueOf(nowMs)
        );

        if (result == null || result.size() < 3) {
            return new RateLimitResult(true, capacity, capacity - 1, 0);
        }

        boolean allowed = result.get(0) == 1L;
        long remaining = Math.max(0L, result.get(1));
        long resetAfterSeconds = Math.max(0L, result.get(2));

        return new RateLimitResult(allowed, capacity, remaining, resetAfterSeconds);
    }

    public record RateLimitResult(
            boolean allowed,
            long limit,
            long remaining,
            long resetAfterSeconds
    ) {
    }
}
