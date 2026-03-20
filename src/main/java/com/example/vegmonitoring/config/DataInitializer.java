package com.example.vegmonitoring.config;

import com.example.vegmonitoring.domain.AppUser;
import com.example.vegmonitoring.domain.RegistrationStatus;
import com.example.vegmonitoring.domain.UserRole;
import com.example.vegmonitoring.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.Instant;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initUsers(AppUserRepository userRepository) {
        return args -> {

            String managerEmail = "manager@test.com";

            // Проверяем, существует ли уже менеджер
            if (userRepository.findByEmail(managerEmail).isPresent()) {
                return;
            }

            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            AppUser manager = new AppUser();
            manager.setEmail(managerEmail);
            manager.setFullName("manager");
            manager.setPasswordHash(encoder.encode("12345"));
            manager.setRole(UserRole.MANAGER);
            manager.setRegistrationStatus(RegistrationStatus.APPROVED);
            manager.setActive(true);
            manager.setCreatedAt(Instant.now());
            manager.setUpdatedAt(Instant.now());

            userRepository.save(manager);

            System.out.println(">>> Default manager created (email: manager@test.com, password: 12345)");
        };
    }
}