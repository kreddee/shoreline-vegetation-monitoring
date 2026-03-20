package com.example.vegmonitoring.repository;

import com.example.vegmonitoring.domain.AppUser;
import com.example.vegmonitoring.domain.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmail(String email);

    Optional<AppUser> findByGoogleSub(String googleSub);

    List<AppUser> findAllByRegistrationStatus(RegistrationStatus registrationStatus);
}