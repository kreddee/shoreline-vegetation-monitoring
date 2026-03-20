package com.example.vegmonitoring.service;

import com.example.vegmonitoring.domain.DutyShift;

import java.util.List;

public interface DutyShiftService {

    DutyShift create(DutyShift dutyShift);

    DutyShift getById(Long id);

    List<DutyShift> getAll();

    DutyShift update(Long id, DutyShift dutyShift);

    void delete(Long id);
}