package com.interswitch.transfer.dto;

@Getter
@Setter
@Builder
public class AuthorizationStatusResponse {

    private String authorizationCode;

    private String status;

    private String responseCode;

    private UUID holdId;

    private String amount;

    private String currency;

    private String channel;

    private String merchantName;

    private Instant approvedAt;

    private Instant expiresAt;

    private String idempotencyKey;
}