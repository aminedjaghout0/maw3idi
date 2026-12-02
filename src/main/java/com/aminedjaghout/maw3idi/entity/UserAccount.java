package com.aminedjaghout.maw3idi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * A business owner's login account. Each account owns exactly one
 * business (one-person SaaS model); passwords are BCrypt-hashed and
 * never leave the database.
 */
@Entity
@Table(name = "users", indexes = @Index(name = "idx_user_email", columnList = "email", unique = true))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    /** BCrypt hash — never store or return the raw password. */
    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    /** No cascade on purpose: the business has its own lifecycle
     *  (deleting an owner must not delete the tenant's data). */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false, unique = true)
    private Business business;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
