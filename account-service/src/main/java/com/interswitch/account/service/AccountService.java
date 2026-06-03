package com.banking.account.service;

import com.banking.account.dto.*;

public interface AccountService {
    AccountResponse createAccount(String userId, AccountRequestDto requestDto);
//    AccountResponse getAccount(String userId, String accountNumber);
    BalanceResponse getBalance(String userId, String accountNumber);
    NameEnquiryResponse nameEnquiry(String accountNumber);
    void updateBalance(String accountNumber, BalanceUpdateRequest request);
}
