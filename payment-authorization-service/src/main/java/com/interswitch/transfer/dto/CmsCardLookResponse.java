package com.interswitch.transfer.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CmsCardLookupResponse {

    private UUID cardId;

    private UUID accountId;

    private String panLastFour;

    private String bin;

    private String cardType;

    private String status;

    private LocalDate expiryDate;

    private Integer wrongPinAttempts;
}