package com.banking.account.dto;

import com.banking.commons.enums.AccountStatus;
import com.banking.commons.enums.KycTiers;

import java.math.BigDecimal;

public record AccountResponse(
        String id,
        String accountNumber,
        String accountName,
        String accountType,
        BigDecimal ledgerBalance,
        BigDecimal availableBalance,
        AccountStatus accountStatus,
        KycTiers tiers
) {
}
