package com.interswitch.capstone.domain.entity;

import com.interswitch.capstone.domain.enums.RecordStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * SettlementRecord entity as per LLD specification.
 * Table: settlement_records
 * Purpose: One record within a settlement batch.
 */
@Entity
@Table(name = "settlement_records", indexes = {
        @Index(name = "idx_sr_batch_id", columnList = "batch_id"),
        @Index(name = "idx_sr_settlement_id", columnList = "settlement_id", unique = true),
        @Index(name = "idx_sr_auth_code", columnList = "authorization_code"),
        @Index(name = "idx_sr_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SettlementRecord {

    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "batch_id", nullable = false, length = 50)
    private String batchId;

    @Column(name = "settlement_id", nullable = false, unique = true, length = 36)
    private String settlementId;

    @Column(name = "authorization_code", nullable = false, length = 20)
    private String authorizationCode;

    @Column(name = "settlement_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal settlementAmount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private RecordStatus status = RecordStatus.PENDING;

    @Column(name = "failure_reason", length = 255)
    private String failureReason;

    @Column(name = "processed_at")
    private Instant processedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = java.util.UUID.randomUUID().toString();
        }
        if (this.status == null) {
            this.status = RecordStatus.PENDING;
        }
    }
}
