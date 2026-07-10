package com.interswitch.transfer.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Builder
public class AuditEventDto {

    private UUID eventId;

    private String eventType;

    private String authorizationCode;

    private String amount;

    private String currency;

    private String channel;

    private String responseCode;

    private Instant occurredAt;
}