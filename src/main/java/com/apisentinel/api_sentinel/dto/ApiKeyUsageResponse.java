package com.apisentinel.api_sentinel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiKeyUsageResponse {

    private Long apiKeyId;
    private String keyName;
    private long totalRequests;
    private long successfulRequests;
    private long failedRequests;
    private long rateLimitedRequests;
}
