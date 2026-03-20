package com.example.vegmonitoring.service;

import com.example.vegmonitoring.domain.ObservationResult;
import com.example.vegmonitoring.dto.ObservationReportResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface ObservationResultService {

    ObservationResult create(ObservationResult observationResult);

    ObservationResult getById(Long id);

    List<ObservationResult> getAll();

    ObservationResult update(Long id, ObservationResult observationResult);

    void delete(Long id);

    ObservationReportResponseDto buildReport(LocalDate startDate, LocalDate endDate);
}