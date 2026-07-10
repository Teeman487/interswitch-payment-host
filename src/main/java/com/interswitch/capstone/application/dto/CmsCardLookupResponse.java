package com.interswitch.capstone.application.dto;

import lombok.*;

import java.time.Instant;

/**
 * CMS CardLookupResponse DTO (mirrors CMS CMS-01 response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmsCardLookupResponse {

    private String cardId;
    private String accountId;
    private String panLastFour;
    private String bin;
    private String cardType;
    private String status;
    private String expiryDate;
    private int wrongPinAttempts;
    private Instant createdAt;
}
