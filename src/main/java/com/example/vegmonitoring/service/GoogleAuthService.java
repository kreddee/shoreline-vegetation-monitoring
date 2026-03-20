package com.example.vegmonitoring.service;

import com.example.vegmonitoring.domain.AppUser;
import com.example.vegmonitoring.domain.RegistrationStatus;
import com.example.vegmonitoring.domain.UserRole;
import com.example.vegmonitoring.repository.AppUserRepository;
import com.example.vegmonitoring.security.JwtTokenProvider;
import com.example.vegmonitoring.web.dto.AuthResponse;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;

@Service
@Transactional
public class GoogleAuthService {

    private final AppUserRepository appUserRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final GoogleIdTokenVerifier verifier;

    public GoogleAuthService(
            AppUserRepository appUserRepository,
            JwtTokenProvider jwtTokenProvider,
            @Value("${google.client-id}") String googleClientId
    ) {
        this.appUserRepository = appUserRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        // Создаем GoogleIdTokenVerifier с нужным clientId
        this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), JacksonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(googleClientId))
                .build();
    }

    public AuthResponse loginWithGoogle(String idTokenString) {
        try {
            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google token");
            }

            GoogleIdToken.Payload payload = idToken.getPayload();

            Boolean emailVerified = payload.getEmailVerified();
            if (!Boolean.TRUE.equals(emailVerified)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google email is not verified");
            }

            // Без проверки домена
            String googleSub = payload.getSubject();
            String email = payload.getEmail();
            String fullName = (String) payload.get("name");

            AppUser user = appUserRepository.findByGoogleSub(googleSub)
                    .orElseGet(() -> appUserRepository.findByEmail(email)
                            .map(existing -> {
                                existing.setGoogleSub(googleSub);
                                existing.setFullName(fullName);
                                if (existing.getRole() == null) existing.setRole(UserRole.EMPLOYEE);
                                if (existing.getRegistrationStatus() == null)
                                    existing.setRegistrationStatus(RegistrationStatus.PENDING);
                                existing.setActive(true);
                                return existing;
                            })
                            .orElseGet(() -> {
                                AppUser created = new AppUser();
                                created.setEmail(email);
                                created.setGoogleSub(googleSub);
                                created.setFullName(fullName);
                                created.setRole(UserRole.EMPLOYEE);
                                created.setRegistrationStatus(RegistrationStatus.PENDING);
                                created.setActive(true);
                                return created;
                            }));

            user = appUserRepository.save(user);

            String jwt = jwtTokenProvider.generateToken(user);
            return new AuthResponse(jwt);

        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google authentication failed");
        }
    }
}