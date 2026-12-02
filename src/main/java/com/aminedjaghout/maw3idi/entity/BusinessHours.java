package com.aminedjaghout.maw3idi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Opening hours of a business for one weekday. A closed day is stored
 * as open == null, which the availability calculator treats as "no
 * slots".
 */
@Entity
@Table(name = "business_hours",
       uniqueConstraints = @UniqueConstraint(name = "uq_hours_business_day",
                                             columnNames = {"business_id", "day_of_week"}),
       indexes = @Index(name = "idx_hours_business", columnList = "business_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BusinessHours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    /** ISO day of week: 1 = Monday … 7 = Sunday. */
    @Column(name = "day_of_week", nullable = false)
    private DayOfWeek dayOfWeek;

    /** Null when the business is closed that day. */
    private LocalTime openTime;

    /** Null when the business is closed that day. */
    private LocalTime closeTime;
}
