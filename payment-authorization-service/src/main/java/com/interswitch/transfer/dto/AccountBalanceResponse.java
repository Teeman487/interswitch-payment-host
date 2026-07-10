package com.interswitch.transfer.dto;

@Getter
@Setter
public class AccountBalanceResponse {

    private UUID accountId;

    private String accountNumber;

    private String currency;

    private String ledgerBalance;

    private String overdraftLimit;

    private String totalActiveHolds;

    private String availableBalance;

    private String status;
}