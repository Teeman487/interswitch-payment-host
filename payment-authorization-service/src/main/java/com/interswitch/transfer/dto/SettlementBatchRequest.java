package com.interswitch.transfer.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SettlementBatchRequest {

    private String batchId;

    private LocalDate batchDate;

    private List<SettlementRecordRequest> records;
}