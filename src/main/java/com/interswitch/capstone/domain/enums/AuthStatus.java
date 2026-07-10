package com.interswitch.capstone.domain.enums;

/**
 * Authorization status enum as per LLD specification.
 */
public enum AuthStatus {
    PROCESSING,   // saga is running
    APPROVED,     // saga completed, hold placed
    DECLINED,     // saga rejected before hold (no compensation)
    VOIDED,       // approved then voided (saga compensation)
    FAILED        // saga failed after hold, compensation attempted
}
