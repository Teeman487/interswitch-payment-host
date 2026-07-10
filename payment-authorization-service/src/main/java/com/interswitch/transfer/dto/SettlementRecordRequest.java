package com.interswitch.transfer.dto;

import lombok.Getter;

@Getter
@Setter
public class SettlementRecordRequest {

    private String settlementId;

    private String authorizationCode;

    private String settlementAmount;

    private String currency;
}
