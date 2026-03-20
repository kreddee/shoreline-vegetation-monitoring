package com.example.vegmonitoring.config;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class GoogleTokenVerifierConfig {

    @Bean
    public GoogleIdTokenVerifier googleIdTokenVerifier(
            HttpTransport transport,
            JsonFactory jsonFactory,
            @Value("${google.client-id}") String clientId
    ) {
        return new GoogleIdTokenVerifier.Builder(transport, jsonFactory)
                .setAudience(List.of(clientId))
                .build();
    }
}