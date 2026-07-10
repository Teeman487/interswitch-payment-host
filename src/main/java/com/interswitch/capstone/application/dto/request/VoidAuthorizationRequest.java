package com.interswitch.capstone.application.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * VoidAuthorizationRequest DTO as per LLD (CAP-03 request).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoidAuthorizationRequest {

    @NotBlank(message = "Reason is required")
    @Pattern(regexp = "MERCHANT_CANCELLATION|SAGA_COMPENSATION|CARDHOLDER_REQUEST|TIMEOUT",
            message = "Reason must be one of: MERCHANT_CANCELLATION, SAGA_COMPENSATION, CARDHOLDER_REQUEST, TIMEOUT")
    private String reason;

    private String notes;
}
