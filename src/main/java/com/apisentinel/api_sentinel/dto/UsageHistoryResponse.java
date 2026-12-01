package com.apisentinel.api_sentinel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UsageHistoryResponse {

    private Long id;
    private Long apiKeyId;
    private String keyName;
    private String endpoint;
    private String httpMethod;
    private int responseStatus;
    private LocalDateTime requestedAt;
}
