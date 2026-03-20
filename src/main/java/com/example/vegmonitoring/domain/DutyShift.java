package com.example.vegmonitoring.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "duty_shift", indexes = {
        @Index(columnList = "employee_id", name = "idx_duty_shift_employee_id"),
        @Index(columnList = "zone_id", name = "idx_duty_shift_zone_id"),
        @Index(columnList = "period_id", name = "idx_duty_shift_period_id"),
        @Index(columnList = "shift_date", name = "idx_duty_shift_shift_date"),
        @Index(columnList = "employee_id, shift_date, period_id", name = "uq_duty_shift", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"employee", "zone", "period", "assignedBy"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class DutyShift {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private AppUser employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "zone_id", nullable = false)
    private Zone zone;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "period_id", nullable = false)
    private ShiftPeriod period;

    @Column(name = "shift_date", nullable = false)
    private LocalDate shiftDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assigned_by", nullable = false)
    private AppUser assignedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }
}