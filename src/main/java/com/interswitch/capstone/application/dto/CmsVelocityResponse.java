package com.interswitch.capstone.application.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * CMS VelocityResponse DTO (mirrors CMS CMS-06/CMS-06b response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmsVelocityResponse {

    private String cardTransactionId;
    private String cardId;
    private String authorizationCode;
    private String status;
    private Boolean rolledBack;
    private CounterSummary counters;
    private Instant createdAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CounterSummary {
        private BigDecimal dailySpent;
        private long dailyCount;
        private long velocityCount;
        private int velocityWindowMin;
    }
}
