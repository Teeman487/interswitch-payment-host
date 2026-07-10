package com.interswitch.transfer.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class VoidAuthorizationResponse {

    private String authorizationCode;

    private String status;

    private Boolean holdVoided;

    private Boolean countersRolledBack;

    private Instant voidedAt;
}