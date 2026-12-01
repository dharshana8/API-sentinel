package com.apisentinel.api_sentinel.service;

import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.entity.User;
import com.apisentinel.api_sentinel.exception.ResourceNotFoundException;
import com.apisentinel.api_sentinel.exception.UnauthorizedAccessException;
import com.apisentinel.api_sentinel.repository.ApiKeyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiKeyServiceTest {

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @InjectMocks
    private ApiKeyService apiKeyService;

    private User owner;
    private User otherUser;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(1L);
        owner.setEmail("owner@apisentinel.com");

        otherUser = new User();
        otherUser.setId(2L);
        otherUser.setEmail("other@apisentinel.com");
    }

    @Test
    void hashApiKey_returns64CharSha256Hex() {
        String hash = ApiKeyService.hashApiKey("sk_test_key_123");
        assertNotNull(hash);
        assertEquals(64, hash.length());
        assertTrue(hash.matches("^[0-9a-f]{64}$"));
    }

    @Test
    void createApiKey_savesSha256HashAndReturnsPlaintextOnce() {
        when(apiKeyRepository.existsByKeyHash(anyString())).thenReturn(false);
        when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(inv -> {
            ApiKey saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        ApiKey result = apiKeyService.createApiKey("Billing Service", owner, 30);

        ArgumentCaptor<ApiKey> captor = ArgumentCaptor.forClass(ApiKey.class);
        verify(apiKeyRepository).save(captor.capture());

        assertTrue(result.getKeyHash().startsWith("sk_"));
        assertNotNull(result.getExpiresAt());
        assertTrue(result.isActive());
        assertEquals(64, ApiKeyService.hashApiKey(result.getKeyHash()).length());
    }

    @Test
    void createApiKey_withZeroValidity_setsNullExpiresAt() {
        when(apiKeyRepository.existsByKeyHash(anyString())).thenReturn(false);
        when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(inv -> inv.getArgument(0));

        ApiKey result = apiKeyService.createApiKey("Permanent Key", owner, 0);

        assertNull(result.getExpiresAt());
    }

    @Test
    void revokeApiKey_byOwner_setsActiveFalse() {
        ApiKey key = new ApiKey();
        key.setId(5L);
        key.setUser(owner);
        key.setActive(true);

        when(apiKeyRepository.findById(5L)).thenReturn(Optional.of(key));
        when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(inv -> inv.getArgument(0));

        ApiKey revoked = apiKeyService.revokeApiKey(5L, owner);

        assertFalse(revoked.isActive());
    }

    @Test
    void revokeApiKey_byNonOwner_throwsUnauthorizedAccessException() {
        ApiKey key = new ApiKey();
        key.setId(5L);
        key.setUser(owner);

        when(apiKeyRepository.findById(5L)).thenReturn(Optional.of(key));

        assertThrows(UnauthorizedAccessException.class,
                () -> apiKeyService.revokeApiKey(5L, otherUser));
    }

    @Test
    void revokeApiKey_missingId_throwsResourceNotFoundException() {
        when(apiKeyRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> apiKeyService.revokeApiKey(999L, owner));
    }
}
