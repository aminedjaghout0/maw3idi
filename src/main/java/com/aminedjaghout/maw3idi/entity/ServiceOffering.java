package com.aminedjaghout.maw3idi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * A bookable service of a business (e.g. "Haircut — 30 min — 800 DA").
 * Its duration drives the availability calculation.
 */
@Entity
@Table(name = "services")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ServiceOffering {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    /** Duration in minutes (15–480), validated at the DTO layer. */
    @Column(nullable = false)
    private Integer durationMinutes;

    /** Price in the business's local currency (nullable = free). */
    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    /** Deactivated services hide from the public page but keep history. */
    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
