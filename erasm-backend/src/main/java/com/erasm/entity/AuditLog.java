package com.erasm.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Module 9: Audit Management - append-only trail of critical actions
 * (login, project creation, allocation, approvals, etc).
 */
@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String action; // e.g. "PROJECT_CREATED", "RESOURCE_ALLOCATED"

    @Column(nullable = false, length = 100)
    private String entityType; // e.g. "Project", "Allocation"

    private Long entityId;

    @Column(nullable = false, length = 100)
    private String performedBy;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime performedAt = LocalDateTime.now();

    @Column(length = 500)
    private String details;
}
