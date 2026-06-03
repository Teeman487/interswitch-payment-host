package com.banking.account.service;

import com.banking.account.dto.*;
import com.banking.account.entity.Account;
import com.banking.account.repository.AccountRepository;
import com.banking.account.utils.AccountUtils;
import com.banking.commons.enums.AccountStatus;
import com.banking.commons.enums.TransactionType;
import com.banking.commons.exception.AccountNotFoundException;
import com.banking.commons.exception.InsufficientFundsException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AccountServiceImpl implements AccountService{
    private final AccountRepository accountRepository;

    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountResponse createAccount(String userId, AccountRequestDto requestDto) {
        String accountNumber = AccountUtils.generateAccountNumber();

        Account account = new Account();
        account.setUserId(userId);
        account.setAccountNumber(accountNumber);
        account.setAccountName(userId);
        account.setAccountType(requestDto.accountType());
        account.setAccountStatus(AccountStatus.ACTIVE);

        Account savedAccount = accountRepository.save(account);
        log.info("Account created: {} for userId: {}", accountNumber, userId);
        return mapperToResponse(savedAccount);
    }

    @Override
    public BalanceResponse getBalance(String userId, String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        if (!account.getUserId().equals(userId)) {
            throw new AccountNotFoundException(accountNumber);
        }
        return new BalanceResponse(
                account.getAccountNumber(),
                account.getLedgerBalance(),
                account.getAvailableBalance(),
                account.getCurrency()
        );
    }

    @Override
    public NameEnquiryResponse nameEnquiry(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        return new NameEnquiryResponse(account.getUserId(), account.getAccountNumber());
    }

    @Override
    @Transactional
    public void updateBalance(String accountNumber, BalanceUpdateRequest request) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));

        if (!AccountStatus.ACTIVE.equals(account.getAccountStatus())) {
            throw new AccountNotFoundException(
                    "Account " + accountNumber + " is not active");
        }

        if (request.transactionType() == TransactionType.DEBIT){
            if (account.getAvailableBalance().compareTo(request.amount()) < 0){
                throw new InsufficientFundsException();
            }
            account.setLedgerBalance(account.getLedgerBalance().subtract(request.amount()));
            account.setAvailableBalance(account.getAvailableBalance().subtract(request.amount()));
        }
        else {
            account.setAvailableBalance(account.getAvailableBalance().add(request.amount()));
            account.setLedgerBalance(account.getLedgerBalance().add(request.amount()));
        }
        accountRepository.save(account);
        log.info("Balance updated for account: {} type: {} amount: {}",
                accountNumber,
                request.transactionType(),
                request.amount());
    }

    private AccountResponse mapperToResponse(Account savedAccount) {
        return new AccountResponse(
                savedAccount.getId(),
                savedAccount.getAccountNumber(),
                savedAccount.getAccountName(),
                savedAccount.getAccountType(),
                savedAccount.getLedgerBalance(),
                savedAccount.getAvailableBalance(),
                savedAccount.getAccountStatus(),
                savedAccount.getTiers()
        );
    }
}
