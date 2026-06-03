package com.interswitch.ledger.dtos;

import java.math.BigDecimal;

public record LedgerBalanceResponseDto(
        String accountNumber,
        BigDecimal ledgerBalance
) {
}
