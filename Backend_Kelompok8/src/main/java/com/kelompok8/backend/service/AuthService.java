package com.kelompok8.backend.service;

import com.kelompok8.backend.model.User;
import com.kelompok8.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User register(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }
        String username = rawUsername.trim();
        if (username.length() < 3 || username.length() > 16) {
            throw new IllegalArgumentException("Username must be between 3 and 16 characters");
        }
        if (!username.matches("^[A-Za-z0-9 _-]+$")) {
            throw new IllegalArgumentException("Username may only contain letters, numbers, spaces, _ and -");
        }

        if (rawPassword == null || rawPassword.trim().isEmpty() || rawPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalStateException("Username already taken");
        }

        String passwordHash = passwordEncoder.encode(rawPassword);
        User user = new User(username, passwordHash);
        user.setAuthToken(UUID.randomUUID().toString());
        return userRepository.save(user);
    }

    public User login(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawUsername.trim().isEmpty()
            || rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Username and password are required");
        }

        User user = userRepository.findByUsernameIgnoreCase(rawUsername.trim())
            .orElseThrow(() -> new SecurityException("Invalid username or password"));

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new SecurityException("Invalid username or password");
        }

        user.setAuthToken(UUID.randomUUID().toString());
        return userRepository.save(user);
    }

    public User requireUserByAuthHeader(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new SecurityException("Invalid or missing auth token");
        }
        String token = authHeader.substring("Bearer ".length()).trim();
        if (token.isEmpty()) {
            throw new SecurityException("Invalid or missing auth token");
        }
        return userRepository.findByAuthToken(token)
            .orElseThrow(() -> new SecurityException("Invalid or missing auth token"));
    }
}
