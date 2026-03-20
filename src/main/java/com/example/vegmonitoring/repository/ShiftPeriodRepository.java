package com.example.vegmonitoring.repository;

import com.example.vegmonitoring.domain.ShiftPeriod;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShiftPeriodRepository extends JpaRepository<ShiftPeriod, Short> {

    boolean existsByCode(String code);

    boolean existsBySortOrder(Integer sortOrder);
}