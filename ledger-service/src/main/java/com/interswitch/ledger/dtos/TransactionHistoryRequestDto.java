package com.interswitch.ledger.dtos;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record TransactionHistoryRequestDto(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate from,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate to,
        TransactionType transactionType,
        String cursor,
        int size
) {
}
