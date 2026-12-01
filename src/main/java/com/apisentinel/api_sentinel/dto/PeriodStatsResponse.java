package com.apisentinel.api_sentinel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class PeriodStatsResponse {

    private String period;
    private LocalDateTime from;
    private LocalDateTime to;
    private long totalRequests;
    private long successfulRequests;
    private long failedRequests;
    private long rateLimitedRequests;
}
