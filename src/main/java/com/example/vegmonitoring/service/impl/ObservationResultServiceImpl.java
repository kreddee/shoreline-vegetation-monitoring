package com.example.vegmonitoring.service.impl;

import com.example.vegmonitoring.domain.Density;
import com.example.vegmonitoring.domain.ObservationResult;
import com.example.vegmonitoring.dto.ObservationReportRowDto;
import com.example.vegmonitoring.dto.ObservationReportResponseDto;
import com.example.vegmonitoring.repository.ObservationResultRepository;
import com.example.vegmonitoring.service.ObservationResultService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ObservationResultServiceImpl implements ObservationResultService {

    private final ObservationResultRepository observationResultRepository;

    @Value("${app.report.zone:Europe/Riga}")
    private String reportZone;

    public ObservationResultServiceImpl(ObservationResultRepository observationResultRepository) {
        this.observationResultRepository = observationResultRepository;
    }

    @Override
    public ObservationResult create(ObservationResult observationResult) {
        return observationResultRepository.save(observationResult);
    }

    @Override
    @Transactional(readOnly = true)
    public ObservationResult getById(Long id) {
        return observationResultRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ObservationResult not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ObservationResult> getAll() {
        return observationResultRepository.findAll();
    }

    @Override
    public ObservationResult update(Long id, ObservationResult observationResult) {
        ObservationResult existing = observationResultRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ObservationResult not found: " + id));

        existing.setShift(observationResult.getShift());
        existing.setPlantSpecies(observationResult.getPlantSpecies());
        existing.setDensity(observationResult.getDensity());
        existing.setArea(observationResult.getArea());
        existing.setGpsLat(observationResult.getGpsLat());
        existing.setGpsLon(observationResult.getGpsLon());

        return observationResultRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        if (!observationResultRepository.existsById(id)) {
            throw new EntityNotFoundException("ObservationResult not found: " + id);
        }
        observationResultRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ObservationReportResponseDto buildReport(LocalDate startDate, LocalDate endDate) {

        ZoneId zoneId = ZoneId.of("Europe/Riga");

        Instant from = startDate.atStartOfDay(zoneId).toInstant();
        Instant toExclusive = endDate.plusDays(1).atStartOfDay(zoneId).toInstant();

        List<ObservationResult> results =
                observationResultRepository
                        .findByObservedAtGreaterThanEqualAndObservedAtLessThanOrderByObservedAtAsc(from, toExclusive);

        Map<LocalDate, ObservationReportRowDto> rows = new LinkedHashMap<>();

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            rows.put(date, new ObservationReportRowDto(date));
        }

        for (ObservationResult result : results) {
            ZonedDateTime zdt = result.getObservedAt().atZone(zoneId);

            LocalDate date = zdt.toLocalDate();
            LocalTime time = zdt.toLocalTime();

            ObservationReportRowDto row = rows.get(date);
            if (row == null) continue;

            int slot = getTimeSlot(time);
            if (slot == -1) continue;

            addValue(row, slot, result.getDensity(), result.getArea());
        }

        return new ObservationReportResponseDto(
                startDate,
                endDate,
                new ArrayList<>(rows.values())
        );
    }

    private int getTimeSlot(LocalTime time) {
        if (!time.isBefore(LocalTime.of(8, 0)) && time.isBefore(LocalTime.of(12, 0))) {
            return 0; // 08:00-12:00
        }
        if (!time.isBefore(LocalTime.of(12, 0)) && time.isBefore(LocalTime.of(16, 0))) {
            return 1; // 12:00-16:00
        }
        if (!time.isBefore(LocalTime.of(16, 0)) && time.isBefore(LocalTime.of(20, 0))) {
            return 2; // 16:00-20:00
        }
        return -1;
    }

    private void addValue(ObservationReportRowDto row, int slot, Density density, BigDecimal area) {
        BigDecimal value = area == null ? BigDecimal.ZERO : area;

        switch (slot) {
            case 0 -> { // 08:00-12:00
                switch (density) {
                    case LOW -> row.setMorningGreen(row.getMorningGreen().add(value));
                    case MEDIUM -> row.setMorningYellow(row.getMorningYellow().add(value));
                    case HIGH -> row.setMorningRed(row.getMorningRed().add(value));
                }
            }
            case 1 -> { // 12:00-16:00
                switch (density) {
                    case LOW -> row.setDayGreen(row.getDayGreen().add(value));
                    case MEDIUM -> row.setDayYellow(row.getDayYellow().add(value));
                    case HIGH -> row.setDayRed(row.getDayRed().add(value));
                }
            }
            case 2 -> { // 16:00-20:00
                switch (density) {
                    case LOW -> row.setEveningGreen(row.getEveningGreen().add(value));
                    case MEDIUM -> row.setEveningYellow(row.getEveningYellow().add(value));
                    case HIGH -> row.setEveningRed(row.getEveningRed().add(value));
                }
            }
        }
    }
}