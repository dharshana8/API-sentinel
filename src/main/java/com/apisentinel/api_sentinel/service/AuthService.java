package com.apisentinel.api_sentinel.service;

import com.apisentinel.api_sentinel.dto.LoginRequest;
import com.apisentinel.api_sentinel.dto.LoginResponse;
import com.apisentinel.api_sentinel.entity.User;
import com.apisentinel.api_sentinel.exception.InvalidCredentialsException;
import com.apisentinel.api_sentinel.exception.TooManyRequestsException;
import com.apisentinel.api_sentinel.repository.UserRepository;
import com.apisentinel.api_sentinel.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginAttemptService loginAttemptService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            LoginAttemptService loginAttemptService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.loginAttemptService = loginAttemptService;
    }

    // User Login with Brute-Force Protection
    public LoginResponse login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (loginAttemptService.isBlocked(email)) {
            throw new TooManyRequestsException(
                    "Too many failed login attempts. Please try again in 15 minutes.");
        }

        // Find user by email
        User user = userRepository.findByEmail(email)
                .orElse(null);

        // Verify user exists and password matches
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            loginAttemptService.recordFailedAttempt(email);
            throw new InvalidCredentialsException("Invalid email or password");
        }

        // Reset failed attempts on successful login
        loginAttemptService.resetAttempts(email);

        // Generate JWT token
        String token = jwtService.generateToken(user.getEmail());

        // Return login response
        return new LoginResponse(
                token,
                "Bearer",
                "Login successful"
        );
    }
}
