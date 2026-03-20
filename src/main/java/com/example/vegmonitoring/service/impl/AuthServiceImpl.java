package com.example.vegmonitoring.service.impl;

import com.example.vegmonitoring.domain.AppUser;
import com.example.vegmonitoring.domain.RegistrationStatus;
import com.example.vegmonitoring.dto.auth.LoginRequest;
import com.example.vegmonitoring.dto.auth.TokenResponse;
import com.example.vegmonitoring.repository.AppUserRepository;
import com.example.vegmonitoring.security.JwtTokenProvider;
import com.example.vegmonitoring.service.AuthService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public TokenResponse login(LoginRequest request) {
        AppUser user = appUserRepository.findByEmail(request.email())
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + request.email()));

        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        if (user.getRegistrationStatus() != RegistrationStatus.APPROVED) {
            throw new IllegalStateException("User is not approved yet");
        }

        String token = jwtTokenProvider.generateToken(user);

        return new TokenResponse(
                token,
                "Bearer",
                user.getId(),
                user.getEmail(),
                user.getRole() != null ? user.getRole().name() : null
        );
    }
}