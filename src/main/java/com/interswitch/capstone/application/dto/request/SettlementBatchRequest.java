package com.interswitch.capstone.application.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * SettlementBatchRequest DTO as per LLD (CAP-04 request).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SettlementBatchRequest {

    @NotBlank(message = "Batch ID is required")
    private String batchId;

    @NotBlank(message = "Batch date is required")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Batch date must be in YYYY-MM-DD format")
    private String batchDate;

    @NotEmpty(message = "Records are required")
    @Valid
    private List<SettlementRecordItem> records;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SettlementRecordItem {

        @NotBlank(message = "Settlement ID is required")
        private String settlementId;

        @NotBlank(message = "Authorization code is required")
        private String authorizationCode;

        @NotNull(message = "Settlement amount is required")
        @DecimalMin(value = "0.01", message = "Settlement amount must be at least 0.01")
        private BigDecimal settlementAmount;

        @NotBlank(message = "Currency is required")
        private String currency;
    }
}
