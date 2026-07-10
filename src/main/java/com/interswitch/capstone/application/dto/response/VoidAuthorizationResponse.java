package com.interswitch.capstone.application.dto.response;

import lombok.*;

import java.time.Instant;

/**
 * VoidAuthorizationResponse DTO as per LLD (CAP-03 response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoidAuthorizationResponse {

    private String authorizationCode;
    private String status;
    private boolean holdVoided;
    private boolean countersRolledBack;
    private Instant voidedAt;
}
