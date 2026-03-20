package com.example.vegmonitoring.repository;

import com.example.vegmonitoring.domain.DutyShift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface DutyShiftRepository extends JpaRepository<DutyShift, Long> {

    boolean existsByEmployee_IdAndShiftDateAndPeriod_Id(Long employeeId, LocalDate shiftDate, Short periodId);
}