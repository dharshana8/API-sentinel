package com.apisentinel.api_sentinel.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/client")
@Tag(name = "Client Protected APIs", description = "Rate-limited endpoints authenticated via X-API-KEY")
@SecurityRequirement(name = "apiKeyAuth")
public class ClientApiController {

    // Protected Client API
    @Operation(summary = "Demo protected client endpoint")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request allowed"),
            @ApiResponse(responseCode = "401", description = "Missing, invalid, revoked, or expired API key"),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @GetMapping("/demo")
    public String demoApi() {

        return "Success! Your API Key is valid. Welcome to API Sentinel!";
    }

    // Another protected API
    @Operation(summary = "Protected client data endpoint")
    @GetMapping("/data")
    public String getData() {

        return "API Sentinel: Client data accessed successfully!";
    }

    // Verify API Key owner identification
    @Operation(summary = "Identify the owner of the provided API key")
    @GetMapping("/me")
    public String getOwner(Authentication authentication) {

        return "Authenticated API Key owner: " + authentication.getName();
    }
}