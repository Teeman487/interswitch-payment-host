package com.interswitch.capstone.domain.entity;

import com.interswitch.capstone.domain.enums.BatchStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;

/**
 * SettlementBatch entity as per LLD specification.
 * Table: settlement_batches
 * Purpose: Represents one end-of-day settlement batch file.
 */
@Entity
@Table(name = "settlement_batches", indexes = {
        @Index(name = "idx_batch_batch_id", columnList = "batch_id", unique = true),
        @Index(name = "idx_batch_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SettlementBatch {

    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "batch_id", nullable = false, unique = true, length = 50)
    private String batchId;

    @Column(name = "batch_date", nullable = false)
    private LocalDate batchDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    @Builder.Default
    private BatchStatus status = BatchStatus.RECEIVED;

    @Column(name = "total_records", nullable = false)
    @Builder.Default
    private int totalRecords = 0;

    @Column(nullable = false)
    @Builder.Default
    private int settled = 0;

    @Column(nullable = false)
    @Builder.Default
    private int failed = 0;

    @Column(nullable = false)
    @Builder.Default
    private int voided = 0;

    @Column(name = "accepted_at", nullable = false)
    private Instant acceptedAt;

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
            this.status = BatchStatus.RECEIVED;
        }
        if (this.acceptedAt == null) {
            this.acceptedAt = Instant.now();
        }
    }
}
