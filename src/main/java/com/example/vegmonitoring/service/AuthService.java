package com.example.vegmonitoring.service;

import com.example.vegmonitoring.dto.auth.LoginRequest;
import com.example.vegmonitoring.dto.auth.TokenResponse;

public interface AuthService {
    TokenResponse login(LoginRequest request);
}