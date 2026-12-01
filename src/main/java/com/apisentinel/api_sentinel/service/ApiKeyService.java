package com.apisentinel.api_sentinel.service;

import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.entity.User;
import com.apisentinel.api_sentinel.exception.ResourceNotFoundException;
import com.apisentinel.api_sentinel.exception.UnauthorizedAccessException;
import com.apisentinel.api_sentinel.repository.ApiKeyRepository;

import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

@Service
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public ApiKeyService(ApiKeyRepository apiKeyRepository) {
        this.apiKeyRepository = apiKeyRepository;
    }

    // Generate SHA-256 hash of a plaintext key
    public static String hashApiKey(String plainKey) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(plainKey.getBytes());
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    // Generate a unique plaintext API key
    private String generateUniqueApiKey() {
        byte[] randomBytes = new byte[32];
        String plainKey;
        String hash;

        do {
            secureRandom.nextBytes(randomBytes);
            plainKey = "sk_" + Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(randomBytes);
            hash = hashApiKey(plainKey);
        } while (apiKeyRepository.existsByKeyHash(hash));

        return plainKey;
    }

    // Create and save API key — returns plaintext key inside ApiKey for one-time display
    public ApiKey createApiKey(String keyName, User user, int validityDays) {

        String plainKey = generateUniqueApiKey();
        String hash = hashApiKey(plainKey);

        ApiKey apiKey = new ApiKey();
        apiKey.setKeyHash(hash);
        apiKey.setKeyName(keyName);
        apiKey.setUser(user);
        apiKey.setActive(true);

        // validityDays = 0 means never expires
        if (validityDays > 0) {
            apiKey.setExpiresAt(LocalDateTime.now().plusDays(validityDays));
        }

        ApiKey saved = apiKeyRepository.save(apiKey);

        // Return a detached copy carrying the plaintext key for one-time display
        // so Hibernate dirty-checking never overwrites keyHash in the database
        ApiKey responseCopy = new ApiKey();
        responseCopy.setId(saved.getId());
        responseCopy.setKeyName(saved.getKeyName());
        responseCopy.setUser(saved.getUser());
        responseCopy.setCreatedAt(saved.getCreatedAt());
        responseCopy.setExpiresAt(saved.getExpiresAt());
        responseCopy.setActive(saved.isActive());
        responseCopy.setKeyHash(plainKey);

        return responseCopy;
    }

    // Get all API keys of a user
    public List<ApiKey> getUserApiKeys(User user) {
        return apiKeyRepository.findByUser(user);
    }

    // Revoke an API key
    public ApiKey revokeApiKey(Long id, User user) {

        ApiKey apiKey = apiKeyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("API Key not found"));

        if (!apiKey.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException(
                    "You are not authorized to revoke this API key");
        }

        apiKey.setActive(false);
        return apiKeyRepository.save(apiKey);
    }
}