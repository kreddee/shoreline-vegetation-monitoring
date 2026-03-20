package com.example.vegmonitoring.controller;

import com.example.vegmonitoring.domain.DutyShift;
import com.example.vegmonitoring.service.DutyShiftService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/duty-shifts")
@SecurityRequirement(name = "bearerAuth")
public class DutyShiftController {

    private final DutyShiftService dutyShiftService;

    public DutyShiftController(DutyShiftService dutyShiftService) {
        this.dutyShiftService = dutyShiftService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<DutyShift> create(@RequestBody @Valid DutyShift dutyShift) {
        return ResponseEntity.ok(dutyShiftService.create(dutyShift));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DutyShift> getById(@PathVariable Long id) {
        return ResponseEntity.ok(dutyShiftService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<DutyShift>> getAll() {
        return ResponseEntity.ok(dutyShiftService.getAll());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<DutyShift> update(
            @PathVariable Long id,
            @RequestBody @Valid DutyShift dutyShift
    ) {
        return ResponseEntity.ok(dutyShiftService.update(id, dutyShift));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        dutyShiftService.delete(id);
        return ResponseEntity.noContent().build();
    }
}