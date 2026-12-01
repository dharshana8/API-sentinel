package com.apisentinel.api_sentinel.service;

import com.apisentinel.api_sentinel.dto.RegisterRequest;
import com.apisentinel.api_sentinel.entity.User;
import com.apisentinel.api_sentinel.exception.ResourceNotFoundException;
import com.apisentinel.api_sentinel.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Get user by email (used by controllers to resolve authenticated user)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User registerUser(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String normalizedUsername = request.getUsername().trim();

        // Check duplicate email
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email already registered!");
        }

        // Build user entity from DTO — role is always set to DEVELOPER, never from client
        User user = new User();
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("DEVELOPER");

        return userRepository.save(user);
    }
}