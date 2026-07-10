package com.interswitch.capstone.application.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * AuthorizeRequest DTO as per LLD (CAP-01 request).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthorizeRequest {

    @NotBlank(message = "PAN is required")
    @Pattern(regexp = "\\d{16}", message = "PAN must be exactly 16 digits")
    private String pan;

    @NotBlank(message = "Expiry date is required")
    @Pattern(regexp = "\\d{4}-\\d{2}", message = "Expiry date must be in YYYY-MM format")
    private String expiryDate;

    @NotBlank(message = "PIN block is required")
    private String pinBlock;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
    private BigDecimal amount;

    @NotBlank(message = "Currency is required")
    @Pattern(regexp = "NGN|USD|GBP|EUR", message = "Currency must be one of: NGN, USD, GBP, EUR")
    private String currency;

    @NotBlank(message = "Channel is required")
    @Pattern(regexp = "ATM|POS|ONLINE|MOBILE|USSD", message = "Channel must be one of: ATM, POS, ONLINE, MOBILE, USSD")
    private String channel;

    @Size(max = 40, message = "Merchant name must not exceed 40 characters")
    private String merchantName;

    @Pattern(regexp = "\\d{4}|$", message = "Merchant category code must be exactly 4 digits")
    private String merchantCategoryCode;

    @Size(max = 8, message = "Terminal ID must not exceed 8 characters")
    private String terminalId;

    @NotBlank(message = "Acquirer ID is required")
    private String acquirerId;

    @NotBlank(message = "Retrieval reference number is required")
    @Size(min = 12, max = 12, message = "Retrieval reference number must be exactly 12 characters")
    private String retrievalReferenceNumber;

    @NotBlank(message = "System trace audit number is required")
    @Size(min = 6, max = 6, message = "System trace audit number must be exactly 6 characters")
    private String systemTraceAuditNumber;
}
