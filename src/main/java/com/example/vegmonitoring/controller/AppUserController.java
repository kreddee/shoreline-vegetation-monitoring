package com.example.vegmonitoring.controller;

import com.example.vegmonitoring.domain.AppUser;
import com.example.vegmonitoring.service.AppUserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Validated
@SecurityRequirement(name = "bearerAuth")
public class AppUserController {

    private final AppUserService appUserService;

    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @PostMapping("/google")
    public ResponseEntity<AppUser> loginWithGoogle(
            @RequestParam String email,
            @RequestParam String fullName,
            @RequestParam String googleSub
    ) {
        AppUser user = appUserService.upsertFromGoogle(email, fullName, googleSub);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<AppUser> getById(@PathVariable Long id) {
        return appUserService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<AppUser>> getAll() {
        return ResponseEntity.ok(appUserService.getAllUsers());
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<AppUser>> getPending() {
        return ResponseEntity.ok(appUserService.getPendingRegistrations());
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<AppUser> approve(
            @PathVariable Long id,
            @RequestParam @NotNull Long managerId
    ) {
        return ResponseEntity.ok(appUserService.approveRegistration(id, managerId));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<AppUser> reject(
            @PathVariable Long id,
            @RequestParam @NotNull Long managerId
    ) {
        return ResponseEntity.ok(appUserService.rejectRegistration(id, managerId));
    }
}