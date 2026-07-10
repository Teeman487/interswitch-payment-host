package com.interswitch.capstone.application.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * CBS AccountResponse DTO ( mirrors CBS CBS-01 response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CbsAccountResponse {

    private String accountId;
    private String accountNumber;
    private String ownerId;
    private String currency;
    private BigDecimal ledgerBalance;
    private BigDecimal overdraftLimit;
    private BigDecimal totalActiveHolds;
    private BigDecimal availableBalance;
    private String status;
    private Long holdCount;
    private Instant createdAt;
    private Instant timestamp;
}
