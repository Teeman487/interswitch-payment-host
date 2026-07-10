package com.interswitch.audit.service;

@Service
@RequiredArgsConstructor
@Transactional
public class SettlementServiceImpl
        implements SettlementService {
    private final SettlementBatchRepository batchRepository;

    private final SettlementRecordRepository recordRepository;

    private final AuthorizationRepository authorizationRepository;

    private final AuditService auditService;

    private final KafkaPublisher kafkaPublisher;


    @Override
    public SettlementBatchResponse processBatch(
            SettlementBatchRequest request) {
        SettlementBatch batch =
                new SettlementBatch();

        batch.setBatchId(
                request.getBatchId());

        batch.setBatchDate(
                request.getBatchDate());

        batch.setStatus(
                SettlementBatchStatus.PROCESSING);

        batch.setAcceptedAt(
                Instant.now());

        batchRepository.save(batch);

        int settled = 0;
        int failed = 0;
        int voided = 0;

        for (SettlementRecordRequest record :
                request.getRecords()) {

            AuthorizationTransaction txn =
                    authorizationRepository
                            .findByAuthorizationCode(
                                    record.getAuthorizationCode())
                            .orElse(null);

            if(txn == null) {

                failed++;

                continue;
            }

            if(txn.getStatus()
                    == AuthorizationStatus.VOIDED) {

                voided++;

                continue;
            }

            if(txn.getStatus()
                    == AuthorizationStatus.SETTLED) {

                continue;
            }

            txn.setStatus(
                    AuthorizationStatus.SETTLED);

            txn.setSettledAt(
                    Instant.now());

            authorizationRepository.save(txn);
        }

        SettlementRecord settlement =
                new SettlementRecord();

        settlement.setSettlementId(
                record.getSettlementId());

        settlement.setAuthorizationCode(
                record.getAuthorizationCode());

        settlement.setSettlementAmount(
                record.getSettlementAmount());

        settlement.setCurrency(
                record.getCurrency());

        settlement.setProcessed(true);

        settlement.setProcessedAt(
                Instant.now());

        recordRepository.save(settlement);

        auditService.recordSettlement(txn);
        kafkaPublisher.publishSettlement(txn);
        settled++;

        batch.setSettled(settled);

        batch.setFailed(failed);

        batch.setVoided(voided);

        batch.setTotalRecords(
                request.getRecords().size());

        batch.setProcessedAt(
                Instant.now());

        batch.setStatus(
                SettlementBatchStatus.COMPLETED);

        batchRepository.save(batch);

        return SettlementBatchResponse
                .builder()
                .batchId(
                        batch.getBatchId())
                .status(
                        batch.getStatus().name())
                .recordCount(
                        batch.getTotalRecords())
                .acceptedAt(
                        batch.getAcceptedAt())
                .build();
    }
}
