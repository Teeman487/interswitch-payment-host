package com.interswitch.ledger.dtos;


import java.math.BigDecimal;

public record BalanceUpdateRequest(
//        @NotNull(message = "Amount is required")
//        @Positive(message = "Amount must be positive")
        BigDecimal amount,
//        @NotNull(message = "Transaction type is required")
        TransactionType transactionType
) {
}