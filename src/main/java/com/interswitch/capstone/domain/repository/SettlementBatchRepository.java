package com.interswitch.capstone.domain.repository;

import com.interswitch.capstone.domain.entity.SettlementBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * SettlementBatch repository as per LLD specification.
 */
@Repository
public interface SettlementBatchRepository extends JpaRepository<SettlementBatch, String> {

    Optional<SettlementBatch> findByBatchId(String batchId);

    boolean existsByBatchId(String batchId);
}
