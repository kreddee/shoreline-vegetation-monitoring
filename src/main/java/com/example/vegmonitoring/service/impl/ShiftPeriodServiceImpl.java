package com.example.vegmonitoring.service.impl;

import com.example.vegmonitoring.domain.ShiftPeriod;
import com.example.vegmonitoring.repository.ShiftPeriodRepository;
import com.example.vegmonitoring.service.ShiftPeriodService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ShiftPeriodServiceImpl implements ShiftPeriodService {

    private final ShiftPeriodRepository shiftPeriodRepository;

    public ShiftPeriodServiceImpl(ShiftPeriodRepository shiftPeriodRepository) {
        this.shiftPeriodRepository = shiftPeriodRepository;
    }

    @Override
    public ShiftPeriod create(ShiftPeriod shiftPeriod) {
        if (shiftPeriodRepository.existsByCode(shiftPeriod.getCode())) {
            throw new IllegalStateException("ShiftPeriod with code '" + shiftPeriod.getCode() + "' already exists");
        }

        if (shiftPeriodRepository.existsBySortOrder(shiftPeriod.getSortOrder())) {
            throw new IllegalStateException("ShiftPeriod with sortOrder '" + shiftPeriod.getSortOrder() + "' already exists");
        }

        return shiftPeriodRepository.save(shiftPeriod);
    }

    @Override
    @Transactional(readOnly = true)
    public ShiftPeriod getById(Short id) {
        return shiftPeriodRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ShiftPeriod not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShiftPeriod> getAll() {
        return shiftPeriodRepository.findAll();
    }

    @Override
    public ShiftPeriod update(Short id, ShiftPeriod shiftPeriod) {
        ShiftPeriod existing = shiftPeriodRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ShiftPeriod not found: " + id));

        if (!existing.getCode().equals(shiftPeriod.getCode())
                && shiftPeriodRepository.existsByCode(shiftPeriod.getCode())) {
            throw new IllegalStateException("ShiftPeriod with code '" + shiftPeriod.getCode() + "' already exists");
        }

        if (!existing.getSortOrder().equals(shiftPeriod.getSortOrder())
                && shiftPeriodRepository.existsBySortOrder(shiftPeriod.getSortOrder())) {
            throw new IllegalStateException("ShiftPeriod with sortOrder '" + shiftPeriod.getSortOrder() + "' already exists");
        }

        existing.setCode(shiftPeriod.getCode());
        existing.setLabel(shiftPeriod.getLabel());
        existing.setStartTime(shiftPeriod.getStartTime());
        existing.setEndTime(shiftPeriod.getEndTime());
        existing.setSortOrder(shiftPeriod.getSortOrder());

        return shiftPeriodRepository.save(existing);
    }

    @Override
    public void delete(Short id) {
        if (!shiftPeriodRepository.existsById(id)) {
            throw new EntityNotFoundException("ShiftPeriod not found: " + id);
        }
        shiftPeriodRepository.deleteById(id);
    }
}