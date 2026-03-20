package com.example.vegmonitoring.service.impl;

import com.example.vegmonitoring.domain.AppUser;
import com.example.vegmonitoring.domain.RegistrationStatus;
import com.example.vegmonitoring.domain.UserRole;
import com.example.vegmonitoring.repository.AppUserRepository;
import com.example.vegmonitoring.service.AppUserService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class AppUserServiceImpl implements AppUserService {

    private final AppUserRepository appUserRepository;

    public AppUserServiceImpl(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public AppUser upsertFromGoogle(String email, String fullName, String googleSub) {
        AppUser user = appUserRepository.findByGoogleSub(googleSub)
                .orElseGet(() -> appUserRepository.findByEmail(email)
                        .map(existing -> {
                            existing.setGoogleSub(googleSub);
                            existing.setFullName(fullName);
                            return existing;
                        })
                        .orElseGet(() -> {
                            AppUser created = new AppUser();
                            created.setEmail(email);
                            created.setFullName(fullName);
                            created.setGoogleSub(googleSub);
                            created.setRegistrationStatus(RegistrationStatus.PENDING);
                            created.setActive(true);
                            return created;
                        }));

        if (user.getRole() == null) {
            user.setRole(UserRole.EMPLOYEE);
        }

        return appUserRepository.save(user);
    }

    @Override
    public Optional<AppUser> findById(Long id) {
        return appUserRepository.findById(id);
    }

    @Override
    public Optional<AppUser> findByEmail(String email) {
        return appUserRepository.findByEmail(email);
    }

    @Override
    public Optional<AppUser> findByGoogleSub(String googleSub) {
        return appUserRepository.findByGoogleSub(googleSub);
    }

    @Override
    public List<AppUser> getPendingRegistrations() {
        return appUserRepository.findAllByRegistrationStatus(RegistrationStatus.PENDING);
    }

    @Override
    public List<AppUser> getAllUsers() {
        return appUserRepository.findAll();
    }

    @Override
    public AppUser approveRegistration(Long userId, Long managerId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        AppUser manager = appUserRepository.findById(managerId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Manager not found"));

        if (manager.getRole() != UserRole.MANAGER) {
            throw new ResponseStatusException(FORBIDDEN, "Only manager can approve");
        }

        user.setRegistrationStatus(RegistrationStatus.APPROVED);
        user.setApprovedBy(manager);
        user.setApprovedAt(Instant.now());
        user.setActive(true);

        if (user.getRole() == null) {
            user.setRole(UserRole.EMPLOYEE);
        }

        return appUserRepository.save(user);
    }

    @Override
    public AppUser rejectRegistration(Long userId, Long managerId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        AppUser manager = appUserRepository.findById(managerId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Manager not found"));

        if (manager.getRole() != UserRole.MANAGER) {
            throw new ResponseStatusException(FORBIDDEN, "Only manager can reject");
        }

        user.setRegistrationStatus(RegistrationStatus.REJECTED);
        user.setApprovedBy(manager);
        user.setApprovedAt(Instant.now());
        user.setActive(false);

        return appUserRepository.save(user);
    }
}