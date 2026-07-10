package com.interswitch.capstone.domain.enums;

/**
 * Saga step enum as per LLD specification.
 */
public enum SagaStep {
    RECEIVED,
    CARD_VALIDATED,
    PIN_VALIDATED,
    STATUS_CHECKED,
    LIMITS_CHECKED,
    BALANCE_CHECKED,
    HOLD_PLACED,
    VELOCITY_RECORDED,
    COMPLETED,
    COMPENSATING,
    COMPENSATED
}
