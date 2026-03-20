package com.example.vegmonitoring.service.impl;

import com.example.vegmonitoring.domain.DutyShift;
import com.example.vegmonitoring.repository.DutyShiftRepository;
import com.example.vegmonitoring.service.DutyShiftService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DutyShiftServiceImpl implements DutyShiftService {

    private final DutyShiftRepository dutyShiftRepository;

    public DutyShiftServiceImpl(DutyShiftRepository dutyShiftRepository) {
        this.dutyShiftRepository = dutyShiftRepository;
    }

    @Override
    public DutyShift create(DutyShift dutyShift) {
        Long employeeId = dutyShift.getEmployee().getId();
        Short periodId = dutyShift.getPeriod().getId();
        if (dutyShiftRepository.existsByEmployee_IdAndShiftDateAndPeriod_Id(
                employeeId, dutyShift.getShiftDate(), periodId)) {
            throw new IllegalStateException(
                    "DutyShift for employee '" + employeeId +
                            "', date '" + dutyShift.getShiftDate() +
                            "' and period '" + periodId + "' already exists"
            );
        }
        return dutyShiftRepository.save(dutyShift);
    }

    @Override
    @Transactional(readOnly = true)
    public DutyShift getById(Long id) {
        return dutyShiftRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DutyShift not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DutyShift> getAll() {
        return dutyShiftRepository.findAll();
    }

    @Override
    public DutyShift update(Long id, DutyShift dutyShift) {
        DutyShift existing = dutyShiftRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DutyShift not found: " + id));

        Long employeeId = dutyShift.getEmployee().getId();
        Short periodId = dutyShift.getPeriod().getId();

        if ((!existing.getEmployee().getId().equals(employeeId)
                || !existing.getShiftDate().equals(dutyShift.getShiftDate())
                || !existing.getPeriod().getId().equals(periodId))
                && dutyShiftRepository.existsByEmployee_IdAndShiftDateAndPeriod_Id(
                employeeId, dutyShift.getShiftDate(), periodId)) {
            throw new IllegalStateException(
                    "DutyShift for employee '" + employeeId +
                            "', date '" + dutyShift.getShiftDate() +
                            "' and period '" + periodId + "' already exists"
            );
        }

        existing.setEmployee(dutyShift.getEmployee());
        existing.setZone(dutyShift.getZone());
        existing.setPeriod(dutyShift.getPeriod());
        existing.setShiftDate(dutyShift.getShiftDate());
        existing.setAssignedBy(dutyShift.getAssignedBy());

        return dutyShiftRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        if (!dutyShiftRepository.existsById(id)) {
            throw new EntityNotFoundException("DutyShift not found: " + id);
        }
        dutyShiftRepository.deleteById(id);
    }
}