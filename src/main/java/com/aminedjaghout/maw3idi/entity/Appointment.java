package com.aminedjaghout.maw3idi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * One booked appointment. Booked by an anonymous client through the
 * public API, managed (confirmed / cancelled) by the business owner.
 * Overlap rules: two appointments conflict when
 * {@code existing.start < new.end && existing.end > new.start}, and
 * CANCELLED appointments never conflict.
 */
@Entity
@Table(name = "appointments", indexes = {
        @Index(name = "idx_appt_business_date", columnList = "business_id, date"),
        @Index(name = "idx_appt_status", columnList = "status")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceOffering service;

    @Column(nullable = false, length = 120)
    private String clientName;

    @Column(nullable = false, length = 40)
    private String clientPhone;

    @Column(length = 160)
    private String clientEmail;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime startTime;

    /** Computed from the service duration at booking time. */
    @Column(nullable = false)
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AppointmentStatus status = AppointmentStatus.PENDING;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
