package com.interswitch.ledger.service;


import com.interswitch.ledger.dtos.*;
import org.springframework.data.domain.Slice;

public interface LedgerService {
    PostingResultDto postDoubleEntry(PostingInstructionDto debitInstruction, PostingInstructionDto creditInstruction);
    Slice<LedgerEntryResponseDto> getTransactionHistory(String accountNumber, TransactionHistoryRequestDto requestDto);
    LedgerBalanceResponseDto getLedgerBalance(String accountNumber);
}
