package com.interswitch.transfer.dto;

import lombok.Getter;

@Getter
@Setter
public class CmsCardLookupRequest {

    private String panHash;

    private String expiryDate;
}