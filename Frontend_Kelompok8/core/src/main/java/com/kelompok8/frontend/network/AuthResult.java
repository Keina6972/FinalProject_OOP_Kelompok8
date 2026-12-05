package com.kelompok8.frontend.network;

public class AuthResult {
    private String userId;
    private String username;
    private String token;
    private String createdAt;

    public AuthResult() {}

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getToken() {
        return token;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
