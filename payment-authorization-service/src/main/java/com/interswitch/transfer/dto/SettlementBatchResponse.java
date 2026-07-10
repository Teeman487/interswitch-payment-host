package com.interswitch.transfer.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Setter
@Builder
public class SettlementBatchResponse {

    private String batchId;

    private String status;

    private Integer recordCount;

    private Instant acceptedAt;
}
