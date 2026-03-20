package com.example.vegmonitoring.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "observation_result", indexes = {
        @Index(columnList = "shift_id", name = "idx_observation_result_shift_id"),
        @Index(columnList = "observed_at", name = "idx_observation_result_observed_at")
})
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"shift"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ObservationResult {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_id", nullable = false)
    private DutyShift shift;

    @Column(name = "observed_at", nullable = false)
    private Instant observedAt;

    @Column(name = "plant_species", nullable = false, length = 200)
    private String plantSpecies;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Density density;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal area;

    @Column(name = "gps_lat", nullable = false, precision = 9, scale = 6)
    private BigDecimal gpsLat;

    @Column(name = "gps_lon", nullable = false, precision = 9, scale = 6)
    private BigDecimal gpsLon;

    @PrePersist
    void prePersist() {
        if (this.observedAt == null) {
            this.observedAt = Instant.now();
        }
    }
}