package com.kelompok8.backend.controller;

import com.kelompok8.backend.model.User;
import com.kelompok8.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody(required = false) Map<String, String> body) {
        try {
            String username = body != null ? body.get("username") : null;
            String password = body != null ? body.get("password") : null;
            User user = authService.register(username, password);
            return ResponseEntity.status(HttpStatus.CREATED).body(toAuthBody(user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", safeMessage(e, "Invalid registration request")));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", safeMessage(e, "Username already taken")));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody(required = false) Map<String, String> body) {
        try {
            String username = body != null ? body.get("username") : null;
            String password = body != null ? body.get("password") : null;
            User user = authService.login(username, password);
            return ResponseEntity.ok(toAuthBody(user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", safeMessage(e, "Username and password are required")));
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", safeMessage(e, "Invalid username or password")));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            User user = authService.requireUserByAuthHeader(authHeader);
            return ResponseEntity.ok(user);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", safeMessage(e, "Invalid or missing auth token")));
        }
    }

    private Map<String, Object> toAuthBody(User user) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", user.getUserId());
        data.put("username", user.getUsername());
        data.put("token", user.getAuthToken());
        data.put("createdAt", user.getCreatedAt());
        return data;
    }

    private String safeMessage(RuntimeException e, String fallback) {
        return e.getMessage() != null ? e.getMessage() : fallback;
    }
}
