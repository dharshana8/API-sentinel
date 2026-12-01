package com.apisentinel.api_sentinel.filter;

import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.service.RateLimitingService;
import com.apisentinel.api_sentinel.service.RateLimitingService.RateLimitResult;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final RateLimitingService rateLimitingService;

    public RateLimitingFilter(RateLimitingService rateLimitingService) {
        this.rateLimitingService = rateLimitingService;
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

        ApiKey apiKey = (ApiKey) request.getAttribute("authenticatedApiKey");

        if (apiKey == null) {
            filterChain.doFilter(request, response);
            return;
        }

        RateLimitResult result = rateLimitingService.tryConsume(apiKey.getId());

        response.setHeader("X-RateLimit-Limit", String.valueOf(result.limit()));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(result.remaining()));
        response.setHeader("X-RateLimit-Reset", String.valueOf(result.resetAfterSeconds()));

        if (!result.allowed()) {
            long retryAfter = Math.max(1L, result.resetAfterSeconds());
            response.setHeader("Retry-After", String.valueOf(retryAfter));
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(
                    "{\"status\":429,\"error\":\"Too Many Requests\","
                    + "\"message\":\"Rate limit exceeded. Please retry after "
                    + retryAfter + " seconds.\"}"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}
