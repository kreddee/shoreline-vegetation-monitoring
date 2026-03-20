package com.example.vegmonitoring.controller;

import com.example.vegmonitoring.domain.ShiftPeriod;
import com.example.vegmonitoring.service.ShiftPeriodService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shift-periods")
@SecurityRequirement(name = "bearerAuth")
public class ShiftPeriodController {

    private final ShiftPeriodService shiftPeriodService;

    public ShiftPeriodController(ShiftPeriodService shiftPeriodService) {
        this.shiftPeriodService = shiftPeriodService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ShiftPeriod> create(@RequestBody @Valid ShiftPeriod shiftPeriod) {
        return ResponseEntity.ok(shiftPeriodService.create(shiftPeriod));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShiftPeriod> getById(@PathVariable Short id) {
        return ResponseEntity.ok(shiftPeriodService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<ShiftPeriod>> getAll() {
        return ResponseEntity.ok(shiftPeriodService.getAll());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ShiftPeriod> update(
            @PathVariable Short id,
            @RequestBody @Valid ShiftPeriod shiftPeriod
    ) {
        return ResponseEntity.ok(shiftPeriodService.update(id, shiftPeriod));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Short id) {
        shiftPeriodService.delete(id);
        return ResponseEntity.noContent().build();
    }
}