package com.interswitch.transfer.dto;

@Getter
@Setter
public class PlaceHoldResponse {

    private UUID holdId;

    private UUID accountId;

    private String authorizationCode;

    private String amount;

    private String currency;

    private String status;

    private Instant expiresAt;

    private Instant createdAt;
}
