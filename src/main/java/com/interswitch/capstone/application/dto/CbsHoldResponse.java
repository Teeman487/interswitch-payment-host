package com.interswitch.capstone.application.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * CBS HoldResponse DTO (mirrors CBS CBS-02/CBS-03/CBS-04 response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CbsHoldResponse {

    private String holdId;
    private String accountId;
    private String authorizationCode;
    private BigDecimal amount;
    private BigDecimal settledAmount;
    private BigDecimal voidedAmount;
    private String currency;
    private String channel;
    private String merchantName;
    private String merchantCategoryCode;
    private String terminalId;
    private String status;
    private Boolean idempotent;
    private String settlementId;
    private String debitEntryId;
    private String creditEntryId;
    private Instant expiresAt;
    private Instant settledAt;
    private Instant voidedAt;
    private String voidReason;
    private Instant createdAt;
}
