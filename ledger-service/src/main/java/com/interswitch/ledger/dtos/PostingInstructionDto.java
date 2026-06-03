package com.interswitch.ledger.dtos;


import java.math.BigDecimal;

public record PostingInstructionDto(
        @NotNull(message = "Transfer id is required")
        String transferId,
        @NotBlank(message = "Account number is required")
        String accountNumber,
        @NotNull(message = "Transaction type is required")
        TransactionType transactionType,
        @NotNull(message = "Amount is required")
        @Positive(message = "Amount cannot be negative")
        BigDecimal amount,
        String narration,
        String channel
) {
}
