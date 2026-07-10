package com.interswitch.capstone.application.dto.response;

import lombok.*;

import java.time.Instant;

/**
 * SettlementBatchResponse DTO as per LLD (CAP-04 response).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SettlementBatchResponse {

    private String batchId;
    private String status;
    private int recordCount;
    private Instant acceptedAt;
}
