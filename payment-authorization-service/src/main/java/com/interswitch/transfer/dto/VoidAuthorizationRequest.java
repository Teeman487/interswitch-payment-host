package com.interswitch.transfer.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VoidAuthorizationRequest {

    private String reason;

    private String notes;
}
