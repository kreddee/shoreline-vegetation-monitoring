package com.example.vegmonitoring.service;

import com.example.vegmonitoring.domain.ShiftPeriod;

import java.util.List;

public interface ShiftPeriodService {

    ShiftPeriod create(ShiftPeriod shiftPeriod);

    ShiftPeriod getById(Short id);

    List<ShiftPeriod> getAll();

    ShiftPeriod update(Short id, ShiftPeriod shiftPeriod);

    void delete(Short id);
}