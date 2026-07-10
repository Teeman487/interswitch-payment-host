package com.interswitch.transfer.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PlaceHoldRequest {

    private String authorizationCode;

    private String amount;

    private String currency;

    private String channel;

    private String merchantName;

    private String merchantCategory;

    private String terminalId;

    private Integer expiryMinutes;
}
