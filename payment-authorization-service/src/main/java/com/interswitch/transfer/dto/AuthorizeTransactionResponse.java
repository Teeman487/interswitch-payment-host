package com.interswitch.transfer.dto;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthorizeTransactionResponse {

    private String responseCode;

    private String responseMessage;

    private String authorizationCode;

    private String idempotencyKey;

    private String pan;

    private String amount;

    private String currency;

    private UUID holdId;

    private Instant approvedAt;

    private Instant declinedAt;

    private Boolean idempotentReplay;
}