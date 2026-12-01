package com.apisentinel.api_sentinel.service;

import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.repository.ApiKeyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApiKeyValidationServiceTest {

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @InjectMocks
    private ApiKeyValidationService validationService;

    @Test
    void validateAndGetApiKey_activeUnexpiredKey_returnsEntity() {
        String plain = "sk_valid_key";
        ApiKey key = new ApiKey();
        key.setId(1L);
        key.setKeyHash(ApiKeyService.hashApiKey(plain));
        key.setActive(true);
        key.setExpiresAt(LocalDateTime.now().plusDays(5));

        when(apiKeyRepository.findByKeyHash(key.getKeyHash())).thenReturn(Optional.of(key));

        assertNotNull(validationService.validateAndGetApiKey(plain));
        assertTrue(validationService.validateApiKey(plain));
    }

    @Test
    void validateAndGetApiKey_revokedKey_returnsNull() {
        String plain = "sk_revoked_key";
        ApiKey key = new ApiKey();
        key.setActive(false);

        when(apiKeyRepository.findByKeyHash(ApiKeyService.hashApiKey(plain)))
                .thenReturn(Optional.of(key));

        assertNull(validationService.validateAndGetApiKey(plain));
        assertFalse(validationService.validateApiKey(plain));
    }

    @Test
    void validateAndGetApiKey_expiredKey_returnsNull() {
        String plain = "sk_expired_key";
        ApiKey key = new ApiKey();
        key.setActive(true);
        key.setExpiresAt(LocalDateTime.now().minusMinutes(1));

        when(apiKeyRepository.findByKeyHash(ApiKeyService.hashApiKey(plain)))
                .thenReturn(Optional.of(key));

        assertNull(validationService.validateAndGetApiKey(plain));
    }

    @Test
    void validateAndGetApiKey_blankKey_returnsNull() {
        assertNull(validationService.validateAndGetApiKey("  "));
        assertNull(validationService.validateAndGetApiKey(null));
    }
}
