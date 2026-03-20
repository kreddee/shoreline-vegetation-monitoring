package com.example.vegmonitoring.repository;

import com.example.vegmonitoring.domain.ObservationResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface ObservationResultRepository extends JpaRepository<ObservationResult, Long> {

    List<ObservationResult> findByObservedAtGreaterThanEqualAndObservedAtLessThanOrderByObservedAtAsc(
            Instant from,
            Instant toExclusive
    );
}