package com.example.vegmonitoring.service.impl;

import com.example.vegmonitoring.domain.Zone;
import com.example.vegmonitoring.repository.ZoneRepository;
import com.example.vegmonitoring.service.ZoneService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ZoneServiceImpl implements ZoneService {

    private final ZoneRepository zoneRepository;

    public ZoneServiceImpl(ZoneRepository zoneRepository) {
        this.zoneRepository = zoneRepository;
    }

    @Override
    public Zone create(Zone zone) {
        if (zoneRepository.existsByName(zone.getName())) {
            throw new IllegalStateException("Zone with name '" + zone.getName() + "' already exists");
        }
        return zoneRepository.save(zone);
    }

    @Override
    @Transactional(readOnly = true)
    public Zone getById(Long id) {
        return zoneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Zone not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Zone> getAll() {
        return zoneRepository.findAll();
    }

    @Override
    public Zone update(Long id, Zone zone) {
        Zone existing = zoneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Zone not found: " + id));

        if (!existing.getName().equals(zone.getName()) && zoneRepository.existsByName(zone.getName())) {
            throw new IllegalStateException("Zone with name '" + zone.getName() + "' already exists");
        }

        existing.setName(zone.getName());
        existing.setDescription(zone.getDescription());
        existing.setCenterLat(zone.getCenterLat());
        existing.setCenterLon(zone.getCenterLon());
        existing.setPolygonGeojson(zone.getPolygonGeojson());

        return zoneRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        if (!zoneRepository.existsById(id)) {
            throw new EntityNotFoundException("Zone not found: " + id);
        }
        zoneRepository.deleteById(id);
    }
}