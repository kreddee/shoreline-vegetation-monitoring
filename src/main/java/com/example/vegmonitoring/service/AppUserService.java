package com.example.vegmonitoring.service;

import com.example.vegmonitoring.domain.AppUser;

import java.util.List;
import java.util.Optional;

public interface AppUserService {

    AppUser upsertFromGoogle(String email, String fullName, String googleSub);

    Optional<AppUser> findById(Long id);

    Optional<AppUser> findByEmail(String email);

    Optional<AppUser> findByGoogleSub(String googleSub);

    List<AppUser> getPendingRegistrations();

    AppUser approveRegistration(Long userId, Long managerId);

    AppUser rejectRegistration(Long userId, Long managerId);

    List<AppUser> getAllUsers();
}