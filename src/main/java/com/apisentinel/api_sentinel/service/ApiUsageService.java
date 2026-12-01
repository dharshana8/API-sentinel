package com.apisentinel.api_sentinel.service;

import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.entity.ApiUsage;
import com.apisentinel.api_sentinel.repository.ApiUsageRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ApiUsageService {

    private final ApiUsageRepository apiUsageRepository;

    public ApiUsageService(ApiUsageRepository apiUsageRepository) {
        this.apiUsageRepository = apiUsageRepository;
    }

    public ApiUsage recordUsage(
            ApiKey apiKey,
            String endpoint,
            String httpMethod,
            int responseStatus) {

        if (apiKey == null) {
            return null;
        }

        ApiUsage usage = new ApiUsage();
        usage.setApiKey(apiKey);
        usage.setEndpoint(endpoint);
        usage.setHttpMethod(httpMethod);
        usage.setResponseStatus(responseStatus);
        usage.setRequestedAt(LocalDateTime.now());

        return apiUsageRepository.save(usage);
    }
}
