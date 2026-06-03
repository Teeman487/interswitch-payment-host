package com.interswitch.ledger.repository;

import com.interswitch.ledger.entities.LedgerEntry;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface LedgerRepository extends JpaRepository<LedgerEntry, String> {
    @Query("""
select l from LedgerEntry l
where l.accountNumber = :accountNumber
and (:from is null or l.valueDate >= :from)
and(:to is null or l.valueDate <= :to)
order by l.postingDate DESC, l.id DESC
""")
    Slice<LedgerEntry> findTransactionHistory(@Param("accountNumber")String accountNumber,
                                              @Param("from") LocalDate from,
                                              @Param("to") LocalDate localDate, Pageable pageable);
    @Query("""
select coalesce(sum(case when l.transactionType = 'CREDIT' then l.amount else - l.amount end), 0)
from LedgerEntry l
where l.accountNumber = :accountNumber
and l.status = 'POSTED'
""")
    BigDecimal calculateLedgerBalance(String accountNumber);

    boolean existsByEntryRef(String entryRef);
}
