package com.apisentinel.api_sentinel.security;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(
                jwtService,
                "secretKey",
                "dGVzdC1qd3Qtc2VjcmV0LWtleS1mb3ItdW5pdC10ZXN0cy1vbmx5LTI1Ni1iaXRz"
        );
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);
    }

    @Test
    void generateAndValidateToken_success() {
        String token = jwtService.generateToken("dev@apisentinel.com");

        assertNotNull(token);
        assertEquals("dev@apisentinel.com", jwtService.extractEmail(token));
        assertTrue(jwtService.isTokenValid(token, "dev@apisentinel.com"));
        assertFalse(jwtService.isTokenValid(token, "other@apisentinel.com"));
    }

    @Test
    void expiredToken_throwsExpiredJwtException() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L);
        String expiredToken = jwtService.generateToken("dev@apisentinel.com");

        assertThrows(ExpiredJwtException.class,
                () -> jwtService.extractEmail(expiredToken));
    }
}
