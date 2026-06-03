package com.interswitch.ledger.dtos;


import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record LedgerEntryResponseDto(
        String ledgerId,
        String entryRef,
        String accountNumber,
        Instant postingDate,
        String transferId,
        TransactionType transactionType,
        BigDecimal amount,
        BigDecimal balanceBefore,
        BigDecimal balanceAfter,
        String narration,
        String channel,
        LocalDate valueDate
) {
}
