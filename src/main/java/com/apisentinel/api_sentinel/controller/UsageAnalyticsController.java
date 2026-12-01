package com.apisentinel.api_sentinel.controller;

import com.apisentinel.api_sentinel.dto.ApiKeyUsageResponse;
import com.apisentinel.api_sentinel.dto.EndpointUsageResponse;
import com.apisentinel.api_sentinel.dto.PeriodStatsResponse;
import com.apisentinel.api_sentinel.dto.UsageHistoryResponse;
import com.apisentinel.api_sentinel.dto.UsageSummaryResponse;
import com.apisentinel.api_sentinel.entity.User;
import com.apisentinel.api_sentinel.service.UsageAnalyticsService;
import com.apisentinel.api_sentinel.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Usage Analytics", description = "Aggregated API usage metrics and request history")
@SecurityRequirement(name = "bearerAuth")
public class UsageAnalyticsController {

    private final UsageAnalyticsService usageAnalyticsService;
    private final UserService userService;

    public UsageAnalyticsController(
            UsageAnalyticsService usageAnalyticsService,
            UserService userService) {
        this.usageAnalyticsService = usageAnalyticsService;
        this.userService = userService;
    }

    @Operation(summary = "Get overall total, successful, failed, and rate-limited request counts")
    @GetMapping("/summary")
    public ResponseEntity<UsageSummaryResponse> getSummary(Authentication authentication) {
        User user = userService.getUserByEmail(authentication.getName());
        return ResponseEntity.ok(usageAnalyticsService.getSummary(user));
    }

    @Operation(summary = "Get today's request statistics")
    @GetMapping("/stats/daily")
    public ResponseEntity<PeriodStatsResponse> getDailyStats(Authentication authentication) {
        User user = userService.getUserByEmail(authentication.getName());
        return ResponseEntity.ok(usageAnalyticsService.getPeriodStats(user, "DAILY"));
    }

    @Operation(summary = "Get last 7 days request statistics")
    @GetMapping("/stats/weekly")
    public ResponseEntity<PeriodStatsResponse> getWeeklyStats(Authentication authentication) {
        User user = userService.getUserByEmail(authentication.getName());
        return ResponseEntity.ok(usageAnalyticsService.getPeriodStats(user, "WEEKLY"));
    }

    @Operation(summary = "Get last 30 days request statistics")
    @GetMapping("/stats/monthly")
    public ResponseEntity<PeriodStatsResponse> getMonthlyStats(Authentication authentication) {
        User user = userService.getUserByEmail(authentication.getName());
        return ResponseEntity.ok(usageAnalyticsService.getPeriodStats(user, "MONTHLY"));
    }

    @Operation(summary = "Get request statistics grouped by API key")
    @GetMapping("/by-key")
    public ResponseEntity<List<ApiKeyUsageResponse>> getUsageByKey(Authentication authentication) {
        User user = userService.getUserByEmail(authentication.getName());
        return ResponseEntity.ok(usageAnalyticsService.getApiKeyWiseUsage(user));
    }

    @Operation(summary = "Get most frequently accessed client endpoints")
    @GetMapping("/top-endpoints")
    public ResponseEntity<List<EndpointUsageResponse>> getTopEndpoints(
            Authentication authentication,
            @RequestParam(defaultValue = "10") int limit) {
        User user = userService.getUserByEmail(authentication.getName());
        return ResponseEntity.ok(usageAnalyticsService.getTopEndpoints(user, limit));
    }

    @Operation(summary = "Get recent API usage history, optionally filtered by apiKeyId")
    @GetMapping("/history")
    public ResponseEntity<List<UsageHistoryResponse>> getHistory(
            Authentication authentication,
            @RequestParam(required = false) Long apiKeyId,
            @RequestParam(defaultValue = "50") int limit) {
        User user = userService.getUserByEmail(authentication.getName());
        return ResponseEntity.ok(usageAnalyticsService.getUsageHistory(user, apiKeyId, limit));
    }
}
