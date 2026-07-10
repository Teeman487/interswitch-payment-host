package com.interswitch.capstone.application.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * AuthorizationStatusResponse DTO as per LLD (CAP-02 response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthorizationStatusResponse {

    private String authorizationCode;
    private String status;
    private String responseCode;
    private String holdId;
    private BigDecimal amount;
    private String currency;
    private String channel;
    private String merchantName;
    private Instant approvedAt;
    private Instant expiresAt;
    private String idempotencyKey;
}
