package com.interswitch.transfer.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthorizeTransactionRequest {

    @NotBlank
    private String pan;

    @NotBlank
    private String expiryDate;

    @NotBlank
    private String pinBlock;

    @NotBlank
    private String amount;

    @NotBlank
    private String currency;

    @NotBlank
    private String channel;

    @NotBlank
    private String merchantName;

    @NotBlank
    private String merchantCategoryCode;

    @NotBlank
    private String terminalId;

    @NotBlank
    private String acquirerId;

    @NotBlank
    private String retrievalReferenceNumber;

    @NotBlank
    private String systemTraceAuditNumber;
}