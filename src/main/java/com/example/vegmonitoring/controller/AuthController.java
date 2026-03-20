package com.example.vegmonitoring.controller;

import com.example.vegmonitoring.dto.auth.LoginRequest;
import com.example.vegmonitoring.dto.auth.TokenResponse;
import com.example.vegmonitoring.web.dto.AuthResponse;
import com.example.vegmonitoring.service.AuthService;
import com.example.vegmonitoring.service.GoogleAuthService;
import com.example.vegmonitoring.web.dto.GoogleLoginRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final GoogleAuthService googleAuthService;

    public AuthController(AuthService authService, GoogleAuthService googleAuthService) {
        this.authService = authService;
        this.googleAuthService = googleAuthService;
    }

    // Email + password
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // Google login
    @PostMapping("/google")
    public ResponseEntity<AuthResponse> loginWithGoogle(@RequestBody @Valid GoogleLoginRequest request) {
        return ResponseEntity.ok(googleAuthService.loginWithGoogle(request.idToken()));
    }
}