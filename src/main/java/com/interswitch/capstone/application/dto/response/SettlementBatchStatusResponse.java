package com.interswitch.capstone.application.dto.response;

import lombok.*;

import java.time.Instant;

/**
 * SettlementBatchStatusResponse DTO as per LLD (CAP-05 response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SettlementBatchStatusResponse {

    private String batchId;
    private String status;
    private int totalRecords;
    private int settled;
    private int failed;
    private int voided;
    private Instant processedAt;
}
