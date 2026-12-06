package com.pm.personalaudioservice.request;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/** A user's request to add a missing catalogue model or fix an existing one. */
@Entity
@Table(name = "catalog_request")
@Getter
@Setter
public class CatalogRequest {

    public enum Kind { IEM, HEADPHONE, PLAYER }
    public enum Type { ADD, CHANGE }
    public enum Status { PENDING, APPROVED, REJECTED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Kind kind;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false, length = 10)
    private Type requestType;

    @Column(name = "product_id")
    private Long productId;

    @Column(length = 60)
    private String brand;

    @Column(length = 60)
    private String model;

    @Column(precision = 12, scale = 2)
    private BigDecimal msrp;

    @Column(nullable = false, length = 2000)
    private String details;

    @Column(name = "requester_id", nullable = false, length = 128)
    private String requesterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Status status;

    @Column(name = "admin_note", length = 1000)
    private String adminNote;

    @Column(name = "reviewer_id", length = 128)
    private String reviewerId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;
}
