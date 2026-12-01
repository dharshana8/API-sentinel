package com.apisentinel.api_sentinel.filter;

import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.service.ApiKeyValidationService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final ApiKeyValidationService apiKeyValidationService;

    public ApiKeyAuthenticationFilter(
            ApiKeyValidationService apiKeyValidationService) {

        this.apiKeyValidationService = apiKeyValidationService;
    }

    // Apply this filter only to client APIs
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

        // Read API key from request header
        String apiKey = request.getHeader("X-API-KEY");

        // Check whether API key exists
        if (apiKey == null || apiKey.isBlank()) {
            writeUnauthorizedResponse(response, "API Key is missing");
            return;
        }

        // Validate API key and load owner
        ApiKey validKey = apiKeyValidationService.validateAndGetApiKey(apiKey);

        if (validKey == null) {
            writeUnauthorizedResponse(response, "Invalid, revoked, or expired API Key");
            return;
        }

        // Attach ApiKey to request for downstream usage tracking and rate limiting
        request.setAttribute("authenticatedApiKey", validKey);

        // Identify the API key owner in SecurityContext
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        validKey.getUser().getEmail(),
                        null,
                        List.of(new SimpleGrantedAuthority(validKey.getUser().getRole()))
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        // Continue request
        filterChain.doFilter(request, response);
    }

    private void writeUnauthorizedResponse(
            HttpServletResponse response,
            String message) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write(
                "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"" + message + "\"}"
        );
    }
}