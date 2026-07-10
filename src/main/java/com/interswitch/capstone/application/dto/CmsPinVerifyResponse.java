package com.interswitch.capstone.application.dto;

import lombok.*;

/**
 * CMS PinVerifyResponse DTO (mirrors CMS CMS-02 response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmsPinVerifyResponse {

    private String cardId;
    private String result;  // MATCH | NO_MATCH
    private int wrongPinAttempts;
    private Integer attemptsRemaining;  // null on MATCH
    private boolean cardBlocked;
}
