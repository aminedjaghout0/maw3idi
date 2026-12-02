package com.aminedjaghout.maw3idi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A business (tenant) — the top-level aggregate of the multi-tenant
 * model. Every service, opening hour and appointment belongs to exactly
 * one business, and all owner operations are scoped by it, so tenant
 * data can never leak across businesses.
 */
@Entity
@Table(name = "businesses", indexes = @Index(name = "idx_business_slug", columnList = "slug", unique = true))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Business {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** URL identifier for the public booking page, e.g. "salon-nour". */
    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(length = 160)
    private String phone;

    @Column(length = 250)
    private String address;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @OneToOne(mappedBy = "business", fetch = FetchType.LAZY)
    private UserAccount owner;

    @OneToMany(mappedBy = "business", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<BusinessHours> businessHours = new ArrayList<>();

    @OneToMany(mappedBy = "business", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ServiceOffering> services = new ArrayList<>();

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
