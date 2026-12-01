package com.apisentinel.api_sentinel.filter;

import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.service.ApiUsageService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class UsageTrackingFilter extends OncePerRequestFilter {

    private final ApiUsageService apiUsageService;

    public UsageTrackingFilter(ApiUsageService apiUsageService) {
        this.apiUsageService = apiUsageService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        if (path == null || path.isEmpty()) {
            path = request.getRequestURI();
        }
        return !path.startsWith("/api/client/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        try {
            filterChain.doFilter(request, response);
        } finally {
            ApiKey apiKey = (ApiKey) request.getAttribute("authenticatedApiKey");
            if (apiKey != null) {
                apiUsageService.recordUsage(
                        apiKey,
                        request.getRequestURI(),
                        request.getMethod(),
                        response.getStatus()
                );
            }
        }
    }
}
