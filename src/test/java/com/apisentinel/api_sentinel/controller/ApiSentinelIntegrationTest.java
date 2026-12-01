package com.apisentinel.api_sentinel.controller;

import com.apisentinel.api_sentinel.service.RateLimitingService;
import com.apisentinel.api_sentinel.service.RateLimitingService.RateLimitResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class ApiSentinelIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private RateLimitingService rateLimitingService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
        when(rateLimitingService.tryConsume(anyLong()))
                .thenReturn(new RateLimitResult(true, 10, 9, 6));
    }

    @Test
    void endToEndFlow_registerLoginGenerateKeyCallClientAndAnalytics() throws Exception {
        String email = "e2e_" + System.nanoTime() + "@apisentinel.com";

        // 1. Register
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "e2euser",
                                  "email": "%s",
                                  "password": "Password@123"
                                }
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email));

        // 2. Login
        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "Password@123"
                                }
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String jwt = objectMapper.readTree(loginRes.getResponse().getContentAsString())
                .get("token").asText();

        // 3. Generate API Key
        MvcResult keyRes = mockMvc.perform(post("/api/keys/generate")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "keyName": "E2E Key",
                                  "validityDays": 30
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.apiKey").isNotEmpty())
                .andReturn();

        JsonNode keyJson = objectMapper.readTree(keyRes.getResponse().getContentAsString());
        String plainApiKey = keyJson.get("apiKey").asText();
        long keyId = keyJson.get("id").asLong();

        // 4. Call protected client endpoints with X-API-KEY
        mockMvc.perform(get("/api/client/demo")
                        .header("X-API-KEY", plainApiKey))
                .andExpect(status().isOk())
                .andExpect(header().string("X-RateLimit-Limit", "10"));

        mockMvc.perform(get("/api/client/me")
                        .header("X-API-KEY", plainApiKey))
                .andExpect(status().isOk())
                .andExpect(content().string("Authenticated API Key owner: " + email));

        // 5. Simulate Rate Limit 429
        when(rateLimitingService.tryConsume(anyLong()))
                .thenReturn(new RateLimitResult(false, 10, 0, 12));

        mockMvc.perform(get("/api/client/demo")
                        .header("X-API-KEY", plainApiKey))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"));

        // 6. Verify Analytics reflects recorded requests
        mockMvc.perform(get("/api/analytics/summary")
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRequests").value(3))
                .andExpect(jsonPath("$.successfulRequests").value(2))
                .andExpect(jsonPath("$.rateLimitedRequests").value(1));

        // 7. Revoke API Key & verify 401 afterward
        mockMvc.perform(put("/api/keys/revoke/" + keyId)
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/client/demo")
                        .header("X-API-KEY", plainApiKey))
                .andExpect(status().isUnauthorized());
    }
}
