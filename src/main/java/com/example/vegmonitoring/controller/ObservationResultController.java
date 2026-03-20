package com.example.vegmonitoring.controller;

import com.example.vegmonitoring.domain.ObservationResult;
import com.example.vegmonitoring.dto.ObservationReportResponseDto;
import com.example.vegmonitoring.service.ObservationResultService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/observation-results")
@SecurityRequirement(name = "bearerAuth")
public class ObservationResultController {

    private final ObservationResultService observationResultService;

    public ObservationResultController(ObservationResultService observationResultService) {
        this.observationResultService = observationResultService;
    }

    @PostMapping
    public ResponseEntity<ObservationResult> create(@RequestBody @Valid ObservationResult observationResult) {
        return ResponseEntity.ok(observationResultService.create(observationResult));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ObservationResult> getById(@PathVariable Long id) {
        return ResponseEntity.ok(observationResultService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<ObservationResult>> getAll() {
        return ResponseEntity.ok(observationResultService.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ObservationResult> update(
            @PathVariable Long id,
            @RequestBody @Valid ObservationResult observationResult
    ) {
        return ResponseEntity.ok(observationResultService.update(id, observationResult));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        observationResultService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/report")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ObservationReportResponseDto> report(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(observationResultService.buildReport(startDate, endDate));
    }
}