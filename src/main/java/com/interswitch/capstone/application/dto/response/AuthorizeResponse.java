package com.interswitch.capstone.application.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * AuthorizeResponse DTO as per LLD (CAP-01 response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthorizeResponse {

    private String responseCode;
    private String responseMessage;
    private String authorizationCode;
    private String idempotencyKey;
    private String pan;
    private BigDecimal amount;
    private String currency;
    private String holdId;
    private Instant approvedAt;
    private boolean idempotentReplay;
    private Instant declinedAt;
}
