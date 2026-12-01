package com.apisentinel.api_sentinel.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiSentinelOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Sentinel — Rate Limiting & Usage Monitoring API")
                        .version("1.0.0")
                        .description(
                                "REST APIs for user authentication (JWT), API key lifecycle management, "
                                + "API key-protected client endpoints with Redis Token Bucket rate limiting, "
                                + "and MySQL-backed usage analytics."
                        ))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT token obtained from POST /api/auth/login"))
                        .addSecuritySchemes("apiKeyAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-API-KEY")
                                .description("Plaintext API key obtained from POST /api/keys/generate")));
    }
}
