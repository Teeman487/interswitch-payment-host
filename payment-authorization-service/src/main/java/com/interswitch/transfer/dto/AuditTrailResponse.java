package com.interswitch.transfer.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AuditTrailResponse {

    private List<AuditEventDto> events;

    private Integer page;

    private Long totalElements;
}
