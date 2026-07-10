package com.interswitch.audit.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SettlementStatusServiceImpl
        implements SettlementStatusService {

    private final SettlementBatchRepository repository;

    @Override
    public SettlementBatchStatusResponse status(
            String batchId) {

        SettlementBatch batch =
                repository
                        .findByBatchId(batchId)
                        .orElseThrow(
                                SettlementBatchNotFoundException::new);

        return SettlementBatchStatusResponse
                .builder()
                .batchId(
                        batchId)
                .status(
                        batch.getStatus().name())
                .totalRecords(
                        batch.getTotalRecords())
                .settled(
                        batch.getSettled())
                .failed(
                        batch.getFailed())
                .voided(
                        batch.getVoided())
                .processedAt(
                        batch.getProcessedAt())
                .build();
    }
}