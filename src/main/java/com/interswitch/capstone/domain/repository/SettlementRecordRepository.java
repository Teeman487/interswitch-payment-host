package com.interswitch.capstone.domain.repository;

import com.interswitch.capstone.domain.entity.SettlementRecord;
import com.interswitch.capstone.domain.enums.RecordStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * SettlementRecord repository as per LLD specification.
 */
@Repository
public interface SettlementRecordRepository extends JpaRepository<SettlementRecord, String> {

    List<SettlementRecord> findByBatchId(String batchId);

    Optional<SettlementRecord> findBySettlementId(String settlementId);

    Optional<SettlementRecord> findByAuthorizationCode(String authorizationCode);

    long countByBatchIdAndStatus(String batchId, RecordStatus status);

    boolean existsBySettlementId(String settlementId);
}
