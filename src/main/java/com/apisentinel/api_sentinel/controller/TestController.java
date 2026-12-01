package com.apisentinel.api_sentinel.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@Tag(name = "Test", description = "JWT verification test endpoint")
@SecurityRequirement(name = "bearerAuth")
public class TestController {

    @Operation(summary = "Verify JWT authentication")
    @GetMapping("/secure")
    public String secureEndpoint(Authentication authentication) {

        return "Welcome " + authentication.getName()
                + "! JWT Authentication Successful.";
    }
}