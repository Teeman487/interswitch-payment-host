package com.interswitch.ledger.service;



import com.interswitch.ledger.dtos.BalanceUpdateRequest;
import com.interswitch.ledger.dtos.LedgerEntryResponseDto;
import com.interswitch.ledger.dtos.PostingInstructionDto;
import com.interswitch.ledger.dtos.PostingResultDto;
import com.interswitch.ledger.entities.LedgerEntry;
import com.interswitch.ledger.repository.LedgerRepository;
import com.interswitch.ledger.service.feignClient.AccountServiceClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
@Service
public class LedgerServiceImpl implements LedgerService {
    private static final Logger log = LoggerFactory.getLogger(LedgerServiceImpl.class);
    private final LedgerRepository ledgerRepository;
    private final AccountServiceClient accountServiceClient;

    public LedgerServiceImpl(LedgerRepository ledgerRepository, AccountServiceClient accountServiceClient) {
        this.ledgerRepository = ledgerRepository;
        this.accountServiceClient = accountServiceClient;
    }

    @Override
    @Transactional
    public PostingResultDto postDoubleEntry(PostingInstructionDto debitInstruction, PostingInstructionDto creditInstruction) {
        BigDecimal debitBalanceBefore = getCurrentBalance(debitInstruction.accountNumber());
        BigDecimal balanceAfter = debitBalanceBefore.subtract(debitInstruction.amount());

        LedgerEntry debitEntry = buildEntry(debitInstruction, debitBalanceBefore, balanceAfter);

        BigDecimal creditBalanceBefore = getCurrentBalance(creditInstruction.accountNumber());
        BigDecimal creditBalanceAfter = debitBalanceBefore.add(creditInstruction.amount());

        LedgerEntry creditEntry = buildEntry(creditInstruction, creditBalanceBefore, creditBalanceAfter);
        ledgerRepository.save(debitEntry);
        ledgerRepository.save(creditEntry);

        notifyAccountService(creditInstruction.accountNumber(), creditInstruction.amount(), TransactionType.CREDIT);

        log.info("Double entry posted successfully - debit:{} credit: {} transfer: {}",
                MaskingUtil.maskAccountNumber(debitInstruction.accountNumber()),
                MaskingUtil.maskAccountNumber(creditInstruction.accountNumber()),
                debitInstruction.transferId());
        return new PostingResultDto(
                debitEntry.getLedgerId(),
                creditEntry.getLedgerId()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Slice<LedgerEntryResponseDto> getTransactionHistory(String accountNumber,
                                                               TransactionHistoryRequestDto requestDto) {
        int size = Math.min(requestDto.size(), 100);
        Slice<LedgerEntry> entries = ledgerRepository
                .findTransactionHistory(accountNumber, requestDto.from(), requestDto.to(),
                        PageRequest.of(0, size));
        return entries.map(this::mapToResponse);
    }


    @Override
    @Transactional(readOnly = true)
    public LedgerBalanceResponseDto getLedgerBalance(String accountNumber) {
        BigDecimal balance = ledgerRepository.calculateLedgerBalance(accountNumber);
        return new LedgerBalanceResponseDto(
                accountNumber, balance
        );
    }
    private BigDecimal getCurrentBalance(@NotBlank(message = "Account number is required") String accountNumber) {
        return ledgerRepository.calculateLedgerBalance(accountNumber);
    }
    private LedgerEntry buildEntry(PostingInstructionDto instruction, BigDecimal debitBalanceBefore,
                                   BigDecimal balanceAfter) {
        String entryRef = instruction.transferId() + "-" + instruction.transactionType().name() + "-" + instruction.accountNumber();

        if (ledgerRepository.existsByEntryRef(entryRef)){
            throw new BankingException(ResponseCodes.DUPLICATE_REFERENCE, "Duplicate entry reference detected", 409);
        }
        LedgerEntry entry = new LedgerEntry();
        entry.setEntryRef(entryRef);
        entry.setAmount(instruction.amount());
        entry.setAccountNumber(instruction.accountNumber());
        entry.setChannel(instruction.channel());
        entry.setBalanceBefore(debitBalanceBefore);
        entry.setBalanceAfter(balanceAfter);
        entry.setNarration(instruction.narration());
        entry.setTransactionType(instruction.transactionType());
        entry.setTransferId(instruction.transferId());
        entry.setStatus(LedgerStatus.POSTED);
        return entry;
    }
    private void notifyAccountService(String accountNumber, BigDecimal amount, TransactionType transactionType) {
        BalanceUpdateRequest request = new BalanceUpdateRequest(amount, transactionType);
        try {
            accountServiceClient.updateBalance(accountNumber, request);
        }catch (Exception e){
            log.error("Exception occurred while calling account service for account: {}", MaskingUtil.maskAccountNumber(accountNumber));
            throw new BankingException(ResponseCodes.INVALID_STATE, "Failed to update balance", 500);
        }
    }
    private LedgerEntryResponseDto mapToResponse(LedgerEntry ledgerEntry) {
        return new LedgerEntryResponseDto(
                ledgerEntry.getLedgerId(),
                ledgerEntry.getEntryRef(),
                ledgerEntry.getAccountNumber(),
                ledgerEntry.getPostingDate(),
                ledgerEntry.getTransferId(),
                ledgerEntry.getTransactionType(),
                ledgerEntry.getAmount(),
                ledgerEntry.getBalanceBefore(),
                ledgerEntry.getBalanceAfter(),
                ledgerEntry.getNarration(),
                ledgerEntry.getChannel(),
                ledgerEntry.getValueDate()
        );
    }
}
