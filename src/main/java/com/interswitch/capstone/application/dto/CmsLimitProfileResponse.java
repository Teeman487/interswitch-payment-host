package com.interswitch.capstone.application.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * CMS LimitProfileResponse DTO (mirrors CMS CMS-04 response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmsLimitProfileResponse {

    private String cardId;
    private BigDecimal singleTransactionLimit;
    private BigDecimal dailyLimit;
    private int velocityMaxTransactions;
    private int velocityWindowMinutes;
    private Map<String, ChannelLimits> channels;
    private CounterSummary currentCounters;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ChannelLimits {
        private BigDecimal singleLimit;
        private BigDecimal dailyLimit;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CounterSummary {
        private BigDecimal dailySpent;
        private long dailyCount;
        private long velocityCount;
    }
}
