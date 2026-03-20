package com.example.vegmonitoring.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class ObservationReportRowDto {

    private LocalDate date;

    private BigDecimal morningGreen = BigDecimal.ZERO;
    private BigDecimal morningYellow = BigDecimal.ZERO;
    private BigDecimal morningRed = BigDecimal.ZERO;

    private BigDecimal dayGreen = BigDecimal.ZERO;
    private BigDecimal dayYellow = BigDecimal.ZERO;
    private BigDecimal dayRed = BigDecimal.ZERO;

    private BigDecimal eveningGreen = BigDecimal.ZERO;
    private BigDecimal eveningYellow = BigDecimal.ZERO;
    private BigDecimal eveningRed = BigDecimal.ZERO;

    public ObservationReportRowDto(LocalDate date) {
        this.date = date;
    }
}