package com.apisentinel.api_sentinel.repository;

import com.apisentinel.api_sentinel.dto.ApiKeyUsageResponse;
import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.entity.ApiUsage;
import com.apisentinel.api_sentinel.entity.User;
import com.apisentinel.api_sentinel.service.ApiKeyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ApiKeyAndUsageRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApiKeyRepository apiKeyRepository;

    @Autowired
    private ApiUsageRepository apiUsageRepository;

    @Test
    void repositoryQueries_returnAccurateAggregatesAndRollback() {
        User user = new User();
        user.setUsername("repotest");
        user.setEmail("repotest_" + System.nanoTime() + "@apisentinel.com");
        user.setPassword("encoded");
        user.setRole("DEVELOPER");
        user = userRepository.save(user);

        String hash = ApiKeyService.hashApiKey("sk_repo_test_" + System.nanoTime());
        ApiKey key = new ApiKey();
        key.setKeyName("Repo Test Key");
        key.setKeyHash(hash);
        key.setUser(user);
        key.setActive(true);
        key = apiKeyRepository.save(key);

        ApiUsage u1 = new ApiUsage();
        u1.setApiKey(key);
        u1.setEndpoint("/api/client/demo");
        u1.setHttpMethod("GET");
        u1.setResponseStatus(200);
        apiUsageRepository.save(u1);

        ApiUsage u2 = new ApiUsage();
        u2.setApiKey(key);
        u2.setEndpoint("/api/client/demo");
        u2.setHttpMethod("GET");
        u2.setResponseStatus(429);
        apiUsageRepository.save(u2);

        ApiKey loaded = apiKeyRepository.findByKeyHash(hash).orElseThrow();
        assertEquals(user.getEmail(), loaded.getUser().getEmail());

        assertEquals(2L, apiUsageRepository.countByApiKeyUser(user));
        assertEquals(1L, apiUsageRepository.countSuccessfulByUser(user));
        assertEquals(1L, apiUsageRepository.countFailedByUser(user));
        assertEquals(1L, apiUsageRepository.countRateLimitedByUser(user));

        List<ApiKeyUsageResponse> byKey = apiUsageRepository.findUsageByApiKeyForUser(user);
        assertEquals(1, byKey.size());
        assertEquals(2L, byKey.get(0).getTotalRequests());
    }
}
