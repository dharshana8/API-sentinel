package com.apisentinel.api_sentinel.controller;

import com.apisentinel.api_sentinel.dto.ApiKeyRequest;
import com.apisentinel.api_sentinel.dto.ApiKeyResponse;
import com.apisentinel.api_sentinel.entity.ApiKey;
import com.apisentinel.api_sentinel.entity.User;
import com.apisentinel.api_sentinel.exception.ResourceNotFoundException;
import com.apisentinel.api_sentinel.repository.UserRepository;
import com.apisentinel.api_sentinel.service.ApiKeyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/keys")
@Tag(name = "API Key Management", description = "Generate, list, and revoke API keys")
@SecurityRequirement(name = "bearerAuth")
public class ApiKeyController {

    private final ApiKeyService apiKeyService;
    private final UserRepository userRepository;

    public ApiKeyController(
            ApiKeyService apiKeyService,
            UserRepository userRepository) {

        this.apiKeyService = apiKeyService;
        this.userRepository = userRepository;
    }

    // Generate API Key
    @Operation(summary = "Generate a new API key (plaintext returned once)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "API key generated"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping("/generate")
    public ResponseEntity<ApiKeyResponse> generateApiKey(
            @Valid @RequestBody ApiKeyRequest request,
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        ApiKey apiKey = apiKeyService.createApiKey(
                request.getKeyName(),
                user,
                request.getValidityDays()
        );

        ApiKeyResponse response = convertToResponse(apiKey, true);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all API Keys
    @Operation(summary = "List all API keys belonging to the authenticated user")
    @GetMapping
    public ResponseEntity<List<ApiKeyResponse>> getApiKeys(
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        List<ApiKeyResponse> response = apiKeyService
                .getUserApiKeys(user)
                .stream()
                .map(apiKey -> convertToResponse(apiKey, false))
                .toList();

        return ResponseEntity.ok(response);
    }

    // Revoke API Key
    @Operation(summary = "Revoke an existing API key")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "API key revoked"),
            @ApiResponse(responseCode = "403", description = "Not authorized to revoke this key"),
            @ApiResponse(responseCode = "404", description = "API key not found")
    })
    @PutMapping("/revoke/{id}")
    public ResponseEntity<ApiKeyResponse> revokeApiKey(
            @PathVariable Long id,
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        ApiKey revokedKey = apiKeyService.revokeApiKey(id, user);

        return ResponseEntity.ok(
                convertToResponse(revokedKey, false)
        );
    }

    // Convert Entity into DTO
    private ApiKeyResponse convertToResponse(
            ApiKey apiKey,
            boolean includeSecret) {

        return new ApiKeyResponse(
                apiKey.getId(),
                includeSecret ? apiKey.getKeyHash() : null,
                apiKey.getKeyName(),
                apiKey.getCreatedAt(),
                apiKey.getExpiresAt(),
                apiKey.isActive()
        );
    }

    // Get authenticated user
    private User getAuthenticatedUser(Authentication authentication) {

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }
}