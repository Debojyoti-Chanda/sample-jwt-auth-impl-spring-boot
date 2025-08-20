package com.fda.auth_service.dto;

public class AuthResponse {
    private String token;

    public AuthResponse(String token) {
        this.token = token;
    }

    // Add this getter method
    public String getToken() {
        return token;
    }
}
