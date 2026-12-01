package com.apisentinel.api_sentinel.service;

import com.apisentinel.api_sentinel.dto.LoginRequest;
import com.apisentinel.api_sentinel.dto.LoginResponse;
import com.apisentinel.api_sentinel.entity.User;
import com.apisentinel.api_sentinel.exception.InvalidCredentialsException;
import com.apisentinel.api_sentinel.exception.TooManyRequestsException;
import com.apisentinel.api_sentinel.repository.UserRepository;
import com.apisentinel.api_sentinel.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private LoginAttemptService loginAttemptService;

    @InjectMocks
    private AuthService authService;

    @Test
    void login_validCredentials_returnsTokenAndResetsAttempts() {
        User user = new User();
        user.setEmail("john@example.com");
        user.setPassword("hashed");

        LoginRequest req = new LoginRequest();
        req.setEmail("john@example.com");
        req.setPassword("Secret@123");

        when(loginAttemptService.isBlocked("john@example.com")).thenReturn(false);
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Secret@123", "hashed")).thenReturn(true);
        when(jwtService.generateToken("john@example.com")).thenReturn("jwt-token");

        LoginResponse response = authService.login(req);

        assertEquals("jwt-token", response.getToken());
        verify(loginAttemptService).resetAttempts("john@example.com");
    }

    @Test
    void login_invalidPassword_recordsAttemptAndThrows401() {
        User user = new User();
        user.setEmail("john@example.com");
        user.setPassword("hashed");

        LoginRequest req = new LoginRequest();
        req.setEmail("john@example.com");
        req.setPassword("wrong");

        when(loginAttemptService.isBlocked("john@example.com")).thenReturn(false);
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(req));
        verify(loginAttemptService).recordFailedAttempt("john@example.com");
    }

    @Test
    void login_whenBlocked_throwsTooManyRequests() {
        LoginRequest req = new LoginRequest();
        req.setEmail("john@example.com");
        req.setPassword("Secret@123");

        when(loginAttemptService.isBlocked("john@example.com")).thenReturn(true);

        assertThrows(TooManyRequestsException.class, () -> authService.login(req));
        verifyNoInteractions(userRepository);
    }
}
