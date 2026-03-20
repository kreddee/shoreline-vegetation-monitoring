package com.example.vegmonitoring.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ObservationReportResponseDto {
    private LocalDate startDate;
    private LocalDate endDate;
    private List<ObservationReportRowDto> rows;

    public ObservationReportResponseDto(LocalDate startDate, LocalDate endDate, List<ObservationReportRowDto> rows) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.rows = rows;
    }
}