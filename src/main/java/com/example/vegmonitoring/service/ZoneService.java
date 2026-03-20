package com.example.vegmonitoring.service;

import com.example.vegmonitoring.domain.Zone;

import java.util.List;

public interface ZoneService {

    Zone create(Zone zone);

    Zone getById(Long id);

    List<Zone> getAll();

    Zone update(Long id, Zone zone);

    void delete(Long id);
}