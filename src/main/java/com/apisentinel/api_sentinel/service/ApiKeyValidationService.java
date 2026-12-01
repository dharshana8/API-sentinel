package com.apisentinel.api_sentinel.service;

import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.repository.ApiKeyRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ApiKeyValidationService {

    private final ApiKeyRepository apiKeyRepository;

    public ApiKeyValidationService(ApiKeyRepository apiKeyRepository) {
        this.apiKeyRepository = apiKeyRepository;
    }

    // Validate API Key and return the ApiKey entity if valid
    public ApiKey validateAndGetApiKey(String plainKey) {

        if (plainKey == null || plainKey.isBlank()) {
            return null;
        }

        String hash = ApiKeyService.hashApiKey(plainKey);

        ApiKey apiKey = apiKeyRepository.findByKeyHash(hash)
                .orElse(null);

        if (apiKey == null) {
            return null;
        }

        if (!apiKey.isActive()) {
            return null;
        }

        // Reject expired API keys, including the exact expiry time
        if (apiKey.getExpiresAt() != null &&
                !apiKey.getExpiresAt().isAfter(LocalDateTime.now())) {
            return null;
        }

        return apiKey;
    }

    // Validate API key
    public boolean validateApiKey(String plainKey) {
        return validateAndGetApiKey(plainKey) != null;
    }

    // Retrieve API key entity using plaintext key
    public ApiKey getApiKeyEntity(String plainKey) {

        if (plainKey == null || plainKey.isBlank()) {
            return null;
        }

        String hash = ApiKeyService.hashApiKey(plainKey);

        return apiKeyRepository.findByKeyHash(hash).orElse(null);
    }
}