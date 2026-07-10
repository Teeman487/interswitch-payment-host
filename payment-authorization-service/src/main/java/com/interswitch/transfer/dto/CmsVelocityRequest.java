package com.interswitch.transfer.dto;

@Getter
@Setter
public class CmsVelocityRequest {

    private String authorizationCode;

    private String retrievalReferenceNumber;

    private String systemTraceAuditNumber;

    private String amount;

    private String currency;

    private String channel;

    private String merchantName;

    private String merchantCategoryCode;

    private String terminalId;

    private String status;

    private String responseCode;

    private Boolean idempotentReplay;
}
