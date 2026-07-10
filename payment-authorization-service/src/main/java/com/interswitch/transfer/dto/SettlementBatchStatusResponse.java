package com.interswitch.transfer.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class SettlementBatchStatusResponse {

    private String batchId;

    private String status;

    private Integer totalRecords;

    private Integer settled;

    private Integer failed;

    private Integer voided;

    private Instant processedAt;
}