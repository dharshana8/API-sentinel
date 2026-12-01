package com.apisentinel.api_sentinel.dto;

import java.time.LocalDateTime;

public class ApiKeyResponse {

    private Long id;
    private String apiKey;
    private String keyName;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private boolean active;

    public ApiKeyResponse(
            Long id,
            String apiKey,
            String keyName,
            LocalDateTime createdAt,
            LocalDateTime expiresAt,
            boolean active) {

        this.id = id;
        this.apiKey = apiKey;
        this.keyName = keyName;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getKeyName() {
        return keyName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public boolean isActive() {
        return active;
    }
}