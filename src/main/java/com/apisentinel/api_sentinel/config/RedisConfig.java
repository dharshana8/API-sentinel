package com.apisentinel.api_sentinel.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class RedisConfig {

    private static final Logger log = LoggerFactory.getLogger(RedisConfig.class);

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
        return new StringRedisTemplate(connectionFactory);
    }

    @Bean
    public ApplicationRunner redisConnectivityVerifier(StringRedisTemplate stringRedisTemplate) {
        return args -> {
            try {
                String pong = stringRedisTemplate.getConnectionFactory()
                        .getConnection()
                        .ping();
                log.info("Redis connectivity verified: PING -> {}", pong);
            } catch (Exception ex) {
                log.warn("Redis connectivity check failed (ensure Redis is running on configured host/port): {}",
                        ex.getMessage());
            }
        };
    }
}
