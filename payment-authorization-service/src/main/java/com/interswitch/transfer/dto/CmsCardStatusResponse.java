package com.interswitch.transfer.dto;

@Getter
@Setter
public class CmsCardStatusResponse {

    private UUID cardId;

    private String status;

    private String blockedReason;

    private Instant blockedAt;
}
