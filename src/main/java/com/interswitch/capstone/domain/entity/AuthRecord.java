package com.interswitch.capstone.domain.entity;

import com.interswitch.capstone.domain.enums.AuthStatus;
import com.interswitch.capstone.domain.enums.SagaStep;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * AuthRecord entity as per LLD specification.
 * Table: auth_records
 * Purpose: Master authorization record. One per auth attempt.
 */
@Entity
@Table(name = "auth_records", indexes = {
        @Index(name = "idx_auth_idempotency_key", columnList = "idempotency_key", unique = true),
        @Index(name = "idx_auth_auth_code", columnList = "authorization_code", unique = true),
        @Index(name = "idx_auth_status", columnList = "status"),
        @Index(name = "idx_auth_created_at", columnList = "created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthRecord {

    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 36)
    private String idempotencyKey;

    @Column(name = "authorization_code", unique = true, length = 20)
    private String authorizationCode;

    @Column(name = "pan_last_four", length = 4)
    private String panLastFour;

    @Column(name = "pan_hash", nullable = false, length = 64)
    private String panHash;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 10)
    private String channel;

    @Column(name = "merchant_name", length = 40)
    private String merchantName;

    @Column(name = "merchant_category_code", length = 4)
    private String merchantCategoryCode;

    @Column(name = "terminal_id", length = 8)
    private String terminalId;

    @Column(name = "acquirer_id", nullable = false, length = 20)
    private String acquirerId;

    @Column(name = "retrieval_reference_number", length = 12)
    private String retrievalReferenceNumber;

    @Column(name = "system_trace_audit_number", length = 6)
    private String systemTraceAuditNumber;

    @Column(name = "card_id", length = 36)
    private String cardId;

    @Column(name = "account_id", length = 36)
    private String accountId;

    @Column(name = "hold_id", length = 36)
    private String holdId;

    @Column(name = "response_code", length = 2)
    private String responseCode;

    @Column(name = "response_message", length = 255)
    private String responseMessage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    @Builder.Default
    private AuthStatus status = AuthStatus.PROCESSING;

    @Enumerated(EnumType.STRING)
    @Column(name = "saga_step", nullable = false, length = 20)
    @Builder.Default
    private SagaStep sagaStep = SagaStep.RECEIVED;

    @Column(name = "idempotent_replay", nullable = false)
    @Builder.Default
    private boolean idempotentReplay = false;

    @Column(name = "processed_at")
    private Instant processedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = java.util.UUID.randomUUID().toString();
        }
        if (this.status == null) {
            this.status = AuthStatus.PROCESSING;
        }
        if (this.sagaStep == null) {
            this.sagaStep = SagaStep.RECEIVED;
        }
    }
}
