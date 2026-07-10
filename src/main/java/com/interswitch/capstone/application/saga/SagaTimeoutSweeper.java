package com.interswitch.capstone.application.saga;

import com.interswitch.capstone.domain.entity.AuthRecord;
import com.interswitch.capstone.domain.enums.AuthStatus;
import com.interswitch.capstone.domain.repository.AuthRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * SagaTimeoutSweeper as per LLD specification.
 * Finds stuck authorizations and triggers compensation.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SagaTimeoutSweeper {

    private final AuthRecordRepository authRecordRepository;
    private final AuthorizationSaga authorizationSaga;

    private static final int TIMEOUT_MINUTES = 5;

    @Scheduled(fixedDelay = 60_000)  // Run every 60 seconds
    @Transactional
    public void sweep() {
        log.info("Running Saga timeout sweeper");

        Instant timeoutThreshold = Instant.now().minus(TIMEOUT_MINUTES, ChronoUnit.MINUTES);

        List<AuthRecord> stuckRecords = authRecordRepository
                .findByStatusAndCreatedAtBefore(AuthStatus.PROCESSING, timeoutThreshold);

        log.info("Found {} stuck authorization records", stuckRecords.size());

        for (AuthRecord record : stuckRecords) {
            log.warn("Found stuck authorization: {}, sagaStep: {}",
                    record.getAuthorizationCode(), record.getSagaStep());

            if (record.getAuthorizationCode() != null) {
                // Trigger compensation
                authorizationSaga.compensate(record.getAuthorizationCode(), "SAGA_TIMEOUT");

                record.setStatus(AuthStatus.FAILED);
                authRecordRepository.save(record);
            }
        }
    }
}
