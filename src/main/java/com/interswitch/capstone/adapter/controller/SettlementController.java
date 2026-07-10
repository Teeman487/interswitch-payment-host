package com.interswitch.capstone.adapter.controller;

import com.interswitch.capstone.application.dto.request.SettlementBatchRequest;
import com.interswitch.capstone.application.dto.response.SettlementBatchResponse;
import com.interswitch.capstone.application.dto.response.SettlementBatchStatusResponse;
import com.interswitch.capstone.application.exception.SettlementBatchNotFoundException;
import com.interswitch.capstone.domain.entity.SettlementBatch;
import com.interswitch.capstone.domain.entity.SettlementRecord;
import com.interswitch.capstone.domain.enums.BatchStatus;
import com.interswitch.capstone.domain.enums.RecordStatus;
import com.interswitch.capstone.domain.repository.SettlementBatchRepository;
import com.interswitch.capstone.domain.repository.SettlementRecordRepository;
import com.interswitch.capstone.infrastructure.client.CbsClient;
import com.interswitch.capstone.infrastructure.event.EventPublisher;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * SettlementController as per LLD specification.
 * Endpoints: CAP-04, CAP-05
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/settlement")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementBatchRepository batchRepository;
    private final SettlementRecordRepository recordRepository;
    private final CbsClient cbsClient;
    private final EventPublisher eventPublisher;

    /**
     * CAP-04: Submit a settlement batch.
     * POST /api/v1/settlement/process
     */
    @PostMapping("/process")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SettlementBatchResponse processBatch(
            @Valid @RequestBody SettlementBatchRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        log.info("POST /api/v1/settlement/process - Processing batch: {}", request.getBatchId());

        // Check if batch already exists
        if (batchRepository.existsByBatchId(request.getBatchId())) {
            log.warn("Batch already exists: {}", request.getBatchId());
            var existingBatch = batchRepository.findByBatchId(request.getBatchId()).orElseThrow();
            return SettlementBatchResponse.builder()
                    .batchId(existingBatch.getBatchId())
                    .status(existingBatch.getStatus().name())
                    .recordCount(existingBatch.getTotalRecords())
                    .acceptedAt(existingBatch.getAcceptedAt())
                    .build();
        }

        // Create batch
        SettlementBatch batch = SettlementBatch.builder()
                .batchId(request.getBatchId())
                .batchDate(LocalDate.parse(request.getBatchDate()))
                .status(BatchStatus.RECEIVED)
                .totalRecords(request.getRecords().size())
                .build();

        batch = batchRepository.save(batch);

        // Create settlement records
        for (SettlementBatchRequest.SettlementRecordItem item : request.getRecords()) {
            SettlementRecord record = SettlementRecord.builder()
                    .batchId(request.getBatchId())
                    .settlementId(item.getSettlementId())
                    .authorizationCode(item.getAuthorizationCode())
                    .settlementAmount(item.getSettlementAmount())
                    .currency(item.getCurrency())
                    .status(RecordStatus.PENDING)
                    .build();

            recordRepository.save(record);
        }

        // Process batch asynchronously (in real implementation, this would be a background job)
        processBatchAsync(batch.getBatchId());

        return SettlementBatchResponse.builder()
                .batchId(batch.getBatchId())
                .status(BatchStatus.PROCESSING.name())
                .recordCount(batch.getTotalRecords())
                .acceptedAt(batch.getAcceptedAt())
                .build();
    }

    /**
     * CAP-05: Get settlement batch status.
     * GET /api/v1/settlement/{batchId}
     */
    @GetMapping("/{batchId}")
    public SettlementBatchStatusResponse getBatchStatus(
            @PathVariable String batchId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        log.info("GET /api/v1/settlement/{} - Getting batch status", batchId);

        SettlementBatch batch = batchRepository.findByBatchId(batchId)
                .orElseThrow(() -> new SettlementBatchNotFoundException(batchId));

        return SettlementBatchStatusResponse.builder()
                .batchId(batch.getBatchId())
                .status(batch.getStatus().name())
                .totalRecords(batch.getTotalRecords())
                .settled(batch.getSettled())
                .failed(batch.getFailed())
                .voided(batch.getVoided())
                .processedAt(batch.getProcessedAt())
                .build();
    }

    private void processBatchAsync(String batchId) {
        log.info("Processing settlement batch: {}", batchId);

        SettlementBatch batch = batchRepository.findByBatchId(batchId).orElseThrow();
        batch.setStatus(BatchStatus.PROCESSING);
        batchRepository.save(batch);

        List<SettlementRecord> records = recordRepository.findByBatchId(batchId);

        int settled = 0;
        int failed = 0;
        int voided = 0;

        for (SettlementRecord record : records) {
            try {
                // In a real implementation, we would:
                // 1. Find the hold ID from the auth record
                // 2. Call CBS to settle the hold
                // 3. Update the record status

                // For now, simulate settlement
                record.setStatus(RecordStatus.SETTLED);
                record.setProcessedAt(Instant.now());
                recordRepository.save(record);

                settled++;

                // Publish event
                eventPublisher.publishSettlementCompleted(record);

            } catch (Exception e) {
                log.error("Failed to settle record: {}", record.getSettlementId(), e);
                record.setStatus(RecordStatus.FAILED);
                record.setFailureReason(e.getMessage());
                record.setProcessedAt(Instant.now());
                recordRepository.save(record);

                failed++;

                // Publish event
                eventPublisher.publishSettlementFailed(record, e.getMessage());
            }
        }

        batch.setSettled(settled);
        batch.setFailed(failed);
        batch.setVoided(voided);
        batch.setStatus(failed > 0 ? BatchStatus.COMPLETED : BatchStatus.COMPLETED);
        batch.setProcessedAt(Instant.now());
        batchRepository.save(batch);

        log.info("Batch {} processed: {} settled, {} failed, {} voided",
                batchId, settled, failed, voided);
    }
}
