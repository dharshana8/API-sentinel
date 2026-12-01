package com.apisentinel.api_sentinel.service;

import com.apisentinel.api_sentinel.dto.ApiKeyUsageResponse;
import com.apisentinel.api_sentinel.dto.EndpointUsageResponse;
import com.apisentinel.api_sentinel.dto.PeriodStatsResponse;
import com.apisentinel.api_sentinel.dto.UsageHistoryResponse;
import com.apisentinel.api_sentinel.dto.UsageSummaryResponse;
import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.entity.ApiUsage;
import com.apisentinel.api_sentinel.entity.User;
import com.apisentinel.api_sentinel.exception.ResourceNotFoundException;
import com.apisentinel.api_sentinel.exception.UnauthorizedAccessException;
import com.apisentinel.api_sentinel.repository.ApiKeyRepository;
import com.apisentinel.api_sentinel.repository.ApiUsageRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsageAnalyticsService {

    private final ApiUsageRepository apiUsageRepository;
    private final ApiKeyRepository apiKeyRepository;

    public UsageAnalyticsService(
            ApiUsageRepository apiUsageRepository,
            ApiKeyRepository apiKeyRepository) {
        this.apiUsageRepository = apiUsageRepository;
        this.apiKeyRepository = apiKeyRepository;
    }

    public UsageSummaryResponse getSummary(User user) {
        long total = apiUsageRepository.countByApiKeyUser(user);
        long successful = apiUsageRepository.countSuccessfulByUser(user);
        long failed = apiUsageRepository.countFailedByUser(user);
        long rateLimited = apiUsageRepository.countRateLimitedByUser(user);

        return new UsageSummaryResponse(total, successful, failed, rateLimited);
    }

    public PeriodStatsResponse getPeriodStats(User user, String period) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime since = switch (period.toUpperCase()) {
            case "DAILY" -> LocalDate.now().atStartOfDay();
            case "WEEKLY" -> now.minusDays(7);
            case "MONTHLY" -> now.minusDays(30);
            default -> throw new IllegalArgumentException("Unsupported period: " + period);
        };

        long total = apiUsageRepository.countByUserSince(user, since);
        long successful = apiUsageRepository.countSuccessfulByUserSince(user, since);
        long failed = apiUsageRepository.countFailedByUserSince(user, since);
        long rateLimited = apiUsageRepository.countRateLimitedByUserSince(user, since);

        return new PeriodStatsResponse(
                period.toUpperCase(),
                since,
                now,
                total,
                successful,
                failed,
                rateLimited
        );
    }

    public List<ApiKeyUsageResponse> getApiKeyWiseUsage(User user) {
        return apiUsageRepository.findUsageByApiKeyForUser(user);
    }

    public List<EndpointUsageResponse> getTopEndpoints(User user, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        return apiUsageRepository.findTopEndpointsForUser(user, PageRequest.of(0, safeLimit));
    }

    public List<UsageHistoryResponse> getUsageHistory(User user, Long apiKeyId, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 200));
        PageRequest pageable = PageRequest.of(0, safeLimit);

        List<ApiUsage> records;
        if (apiKeyId != null) {
            ApiKey apiKey = apiKeyRepository.findById(apiKeyId)
                    .orElseThrow(() -> new ResourceNotFoundException("API Key not found"));

            if (!apiKey.getUser().getId().equals(user.getId())) {
                throw new UnauthorizedAccessException(
                        "You are not authorized to view usage for this API key");
            }
            records = apiUsageRepository.findByApiKeyAndApiKeyUserOrderByRequestedAtDesc(
                    apiKey, user, pageable);
        } else {
            records = apiUsageRepository.findByApiKeyUserOrderByRequestedAtDesc(user, pageable);
        }

        return records.stream()
                .map(u -> new UsageHistoryResponse(
                        u.getId(),
                        u.getApiKey().getId(),
                        u.getApiKey().getKeyName(),
                        u.getEndpoint(),
                        u.getHttpMethod(),
                        u.getResponseStatus(),
                        u.getRequestedAt()
                ))
                .toList();
    }
}
