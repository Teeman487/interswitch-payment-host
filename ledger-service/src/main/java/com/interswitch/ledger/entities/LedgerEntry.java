package com.interswitch.ledger.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data
@Entity
@Getter
@Setter
@Table(indexes = {
        @Index(name = "idx_ledger_posting", columnList = "account_number, posting_date DESC"),
        @Index(name = "idx_ledger_transfer", columnList = "transfer_id")
})
public class LedgerEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String ledgerId;
    @Column(nullable = false, unique = true)
    private String entryRef;
    @Column(nullable = false)
    private String accountNumber;
    private Instant postingDate =  Instant.now();
    private String transferId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;
    private BigDecimal amount;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private String narration;
    private String channel;
    private LedgerStatus status;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reversed_by")
    private LedgerEntry reversedBy;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reversal_of")
    private LedgerEntry reversalOf;
    private Instant createdAt =  Instant.now();
    private LocalDate valueDate;
}
