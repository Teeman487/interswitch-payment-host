package com.interswitch.capstone.application.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * AuditTrailResponse DTO as per LLD (CAP-06 response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditTrailResponse {

    private List<AuditEventItem> events;
    private int page;
    private long totalElements;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AuditEventItem {
        private String eventId;
        private String eventType;
        private String authorizationCode;
        private BigDecimal amount;
        private String currency;
        private String channel;
        private String responseCode;
        private Instant occurredAt;
    }
}
