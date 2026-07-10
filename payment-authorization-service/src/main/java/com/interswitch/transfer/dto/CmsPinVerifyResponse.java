package com.interswitch.transfer.dto;

@Getter
@Setter
public class CmsPinVerifyResponse {

    private UUID cardId;

    private String result;

    private Integer wrongPinAttempts;

    private Integer attemptsRemaining;

    private Boolean cardBlocked;
}
