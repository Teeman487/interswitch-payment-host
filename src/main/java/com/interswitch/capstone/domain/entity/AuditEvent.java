package com.interswitch.capstone.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * AuditEvent entity as per LLD specification.
 * Table: audit_events
 * Purpose: Immutable event log entry. Written once by Kafka consumer.
 */
@Entity
@Table(name = "audit_events", indexes = {
        @Index(name = "idx_ae_event_id", columnList = "event_id", unique = true),
        @Index(name = "idx_ae_topic", columnList = "topic"),
        @Index(name = "idx_ae_auth_code", columnList = "authorization_code"),
        @Index(name = "idx_ae_occurred_at", columnList = "occurred_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditEvent {

    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "event_id", nullable = false, unique = true, length = 36)
    private String eventId;

    @Column(nullable = false, length = 50)
    private String topic;

    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    @Column(name = "authorization_code", length = 20)
    private String authorizationCode;

    @Column(name = "pan_last_four", length = 4)
    private String panLastFour;

    @Column(precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(length = 3)
    private String currency;

    @Column(name = "response_code", length = 2)
    private String responseCode;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @CreationTimestamp
    @Column(name = "recorded_at", nullable = false, updatable = false)
    private Instant recordedAt;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = java.util.UUID.randomUUID().toString();
        }
    }
}
