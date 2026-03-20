package com.example.vegmonitoring.dto.auth;

public record TokenResponse(
        String token,
        String tokenType,
        Long userId,
        String email,
        String role
) {
}