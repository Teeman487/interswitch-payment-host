package com.interswitch.capstone.application.saga;

import com.interswitch.capstone.application.dto.*;
import com.interswitch.capstone.application.dto.request.AuthorizeRequest;
import com.interswitch.capstone.application.dto.response.AuthorizeResponse;
import com.interswitch.capstone.domain.entity.AuthRecord;
import com.interswitch.capstone.domain.enums.AuthStatus;
import com.interswitch.capstone.domain.enums.SagaStep;
import com.interswitch.capstone.domain.repository.AuthRecordRepository;
import com.interswitch.capstone.infrastructure.client.CbsClient;
import com.interswitch.capstone.infrastructure.client.CmsClient;
import com.interswitch.capstone.infrastructure.event.EventPublisher;
import com.interswitch.capstone.infrastructure.mapper.IsoResponseMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.UUID;

/**
 * Authorization Saga orchestrator as per LLD specification.
 * The heart of the system. Orchestrates the full auth flow.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthorizationSaga {

    private final AuthRecordRepository authRecordRepository;
    private final CmsClient cmsClient;
    private final CbsClient cbsClient;
    private final IsoResponseMapper isoMapper;
    private final EventPublisher eventPublisher;

    private static final int DEFAULT_EXPIRY_MINUTES = 10080;  // 7 days
    private static final int MAX_VELOCITY_ATTEMPTS = 3;

    @Transactional
    public AuthorizeResponse execute(String idempotencyKey, AuthorizeRequest request) {
        log.info("Starting authorization saga for idempotencyKey: {}", idempotencyKey);

        // Check for existing record (idempotency)
        var existingRecord = authRecordRepository.findByIdempotencyKey(idempotencyKey);
        if (existingRecord.isPresent()) {
            log.info("Idempotency key found, returning cached response");
            return buildResponseFromRecord(existingRecord.get(), true);
        }

        // Create auth record
        AuthRecord authRecord = createAuthRecord(idempotencyKey, request);

        try {
            // Step 1: Validate Card (CMS-01)
            var cardLookup = step1_validateCard(authRecord, request);

            // Step 2: Validate PIN (CMS-02)
            var pinResult = step2_validatePin(authRecord, request, cardLookup.getCardId());
            if (pinResult != null) {
                return fail(authRecord, pinResult, isoMapper.getResponseMessage(pinResult));
            }

            // Step 3: Check Card Status (CMS-03)
            var statusResult = step3_checkCardStatus(authRecord, cardLookup.getCardId());
            if (statusResult != null) {
                return fail(authRecord, statusResult, isoMapper.getResponseMessage(statusResult));
            }

            // Step 4: Check Limits (CMS-04)
            var limitResult = step4_checkLimits(authRecord, request, cardLookup.getCardId());
            if (limitResult != null) {
                return fail(authRecord, limitResult, isoMapper.getResponseMessage(limitResult));
            }

            // Step 5: Balance Enquiry (CBS-01)
            var balanceResult = step5_balanceEnquiry(authRecord, request, cardLookup.getAccountId());
            if (balanceResult != null) {
                return fail(authRecord, balanceResult, isoMapper.getResponseMessage(balanceResult));
            }

            // Step 6: Place Hold (CBS-02) - SAGA BOUNDARY
            CbsHoldResponse hold;
            try {
                hold = step6_placeHold(authRecord, request, cardLookup.getAccountId());
            } catch (Exception e) {
                return fail(authRecord, "96", "System malfunction - CBS unavailable");
            }

            // Step 7: Record Velocity (CMS-06)
            try {
                step7_recordVelocity(authRecord, request, cardLookup.getCardId());
            } catch (Exception e) {
                log.warn("Velocity recording failed, but hold was placed. Continuing.");
            }

            // Step 8: Complete
            return step8_complete(authRecord, hold.getHoldId());

        } catch (Exception e) {
            log.error("Unexpected error in authorization saga: {}", e.getMessage(), e);
            return fail(authRecord, "96", "System malfunction");
        }
    }

    private CmsCardLookupResponse step1_validateCard(AuthRecord authRecord, AuthorizeRequest request) {
        log.info("Step 1: Validating card");
        authRecord.setSagaStep(SagaStep.CARD_VALIDATED);

        String panHash = hashPan(request.getPan());
        authRecord.setPanHash(panHash);
        authRecord.setPanLastFour(request.getPan().substring(request.getPan().length() - 4));

        return cmsClient.lookupCard(panHash, request.getExpiryDate());
    }

    private String step2_validatePin(AuthRecord authRecord, AuthorizeRequest request, String cardId) {
        log.info("Step 2: Validating PIN");
        authRecord.setSagaStep(SagaStep.PIN_VALIDATED);

        // For this capstone, we assume pinBlock is decrypted to plain PIN
        // In production, decrypt pinBlock using terminal's PEK first
        String plainPin = request.getPinBlock();  // Simplified for demo

        CmsPinVerifyResponse response = cmsClient.verifyPin(cardId, plainPin);

        if ("NO_MATCH".equals(response.getResult())) {
            return isoMapper.mapPinResultToIsoCode(response.getResult(), response.isCardBlocked());
        }

        return null;  // Continue
    }

    private String step3_checkCardStatus(AuthRecord authRecord, String cardId) {
        log.info("Step 3: Checking card status");
        authRecord.setSagaStep(SagaStep.STATUS_CHECKED);

        CmsCardLookupResponse response = cmsClient.getCardStatus(cardId);
        authRecord.setCardId(response.getCardId());
        authRecord.setAccountId(response.getAccountId());

        return isoMapper.mapCardStatusToIsoCode(response.getStatus());
    }

    private String step4_checkLimits(AuthRecord authRecord, AuthorizeRequest request, String cardId) {
        log.info("Step 4: Checking limits");
        authRecord.setSagaStep(SagaStep.LIMITS_CHECKED);

        CmsLimitProfileResponse profile = cmsClient.getLimitProfile(cardId);

        BigDecimal amount = request.getAmount();
        String channel = request.getChannel();

        // Check single transaction limit
        BigDecimal singleLimit = profile.getChannels().get(channel) != null &&
                profile.getChannels().get(channel).getSingleLimit() != null ?
                profile.getChannels().get(channel).getSingleLimit() :
                profile.getSingleTransactionLimit();

        if (amount.compareTo(singleLimit) > 0) {
            return isoMapper.mapLimitBreachToIsoCode("SINGLE_LIMIT");
        }

        // Check daily limit
        BigDecimal dailySpent = profile.getCurrentCounters().getDailySpent();
        BigDecimal dailyLimit = profile.getChannels().get(channel) != null &&
                profile.getChannels().get(channel).getDailyLimit() != null ?
                profile.getChannels().get(channel).getDailyLimit() :
                profile.getDailyLimit();

        if (dailySpent.add(amount).compareTo(dailyLimit) > 0) {
            return isoMapper.mapLimitBreachToIsoCode("DAILY_LIMIT");
        }

        // Check velocity limit
        long velocityCount = profile.getCurrentCounters().getVelocityCount();
        if (velocityCount >= profile.getVelocityMaxTransactions()) {
            return isoMapper.mapLimitBreachToIsoCode("VELOCITY_LIMIT");
        }

        return null;  // Continue
    }

    private String step5_balanceEnquiry(AuthRecord authRecord, AuthorizeRequest request, String accountId) {
        log.info("Step 5: Balance enquiry");
        authRecord.setSagaStep(SagaStep.BALANCE_CHECKED);

        CbsAccountResponse account = cbsClient.getBalance(accountId);

        if (account.getAvailableBalance().compareTo(request.getAmount()) < 0) {
            return "51";  // Insufficient funds
        }

        return null;  // Continue
    }

    private CbsHoldResponse step6_placeHold(AuthRecord authRecord, AuthorizeRequest request, String accountId) {
        log.info("Step 6: Placing hold - SAGA BOUNDARY");
        authRecord.setSagaStep(SagaStep.HOLD_PLACED);

        String authCode = generateAuthCode();
        authRecord.setAuthorizationCode(authCode);

        return cbsClient.placeHold(
                accountId,
                authCode,
                request.getAmount(),
                request.getCurrency(),
                request.getChannel(),
                request.getMerchantName(),
                request.getMerchantCategoryCode(),
                request.getTerminalId(),
                DEFAULT_EXPIRY_MINUTES
        );
    }

    private void step7_recordVelocity(AuthRecord authRecord, AuthorizeRequest request, String cardId) {
        log.info("Step 7: Recording velocity");
        authRecord.setSagaStep(SagaStep.VELOCITY_RECORDED);

        cmsClient.recordVelocityEvent(
                cardId,
                authRecord.getAuthorizationCode(),
                request.getRetrievalReferenceNumber(),
                request.getSystemTraceAuditNumber(),
                request.getAmount(),
                request.getCurrency(),
                request.getChannel(),
                request.getMerchantName(),
                request.getMerchantCategoryCode(),
                request.getTerminalId(),
                "APPROVED",
                "00",
                false
        );
    }

    private AuthorizeResponse step8_complete(AuthRecord authRecord, String holdId) {
        log.info("Step 8: Completing authorization");
        authRecord.setSagaStep(SagaStep.COMPLETED);
        authRecord.setStatus(AuthStatus.APPROVED);
        authRecord.setResponseCode("00");
        authRecord.setResponseMessage("Approved");
        authRecord.setHoldId(holdId);
        authRecord.setProcessedAt(Instant.now());

        authRecordRepository.save(authRecord);

        // Publish event
        eventPublisher.publishAuthorizationApproved(authRecord);

        return buildResponseFromRecord(authRecord, false);
    }

    private AuthorizeResponse fail(AuthRecord authRecord, String responseCode, String responseMessage) {
        log.info("Authorization failed: {} - {}", responseCode, responseMessage);
        authRecord.setStatus(AuthStatus.DECLINED);
        authRecord.setResponseCode(responseCode);
        authRecord.setResponseMessage(responseMessage);
        authRecord.setProcessedAt(Instant.now());

        authRecordRepository.save(authRecord);

        // Publish event
        eventPublisher.publishAuthorizationDeclined(authRecord);

        return AuthorizeResponse.builder()
                .responseCode(responseCode)
                .responseMessage(responseMessage)
                .idempotencyKey(authRecord.getIdempotencyKey())
                .pan(maskPan(authRecord.getPanLastFour()))
                .amount(authRecord.getAmount())
                .currency(authRecord.getCurrency())
                .declinedAt(Instant.now())
                .idempotentReplay(false)
                .build();
    }

    /**
     * Saga compensation - called when steps after hold placement fail.
     */
    @Transactional
    public void compensate(String authorizationCode, String reason) {
        log.info("Compensating authorization: {}, reason: {}", authorizationCode, reason);

        var authRecordOpt = authRecordRepository.findByAuthorizationCode(authorizationCode);
        if (authRecordOpt.isEmpty()) {
            log.warn("Cannot compensate - authorization not found: {}", authorizationCode);
            return;
        }

        AuthRecord authRecord = authRecordOpt.get();
        authRecord.setSagaStep(SagaStep.COMPENSATING);

        try {
            // 1. Void the hold
            if (authRecord.getHoldId() != null) {
                cbsClient.voidHold(authRecord.getHoldId(), "SAGA_COMPENSATION", "authorization-host", reason);
            }

            // 2. Rollback velocity counters
            if (authRecord.getCardId() != null) {
                cmsClient.rollbackVelocityCounters(
                        authRecord.getCardId(),
                        authorizationCode,
                        authRecord.getAmount(),
                        "SAGA_COMPENSATION"
                );
            }

            authRecord.setStatus(AuthStatus.VOIDED);
            authRecord.setSagaStep(SagaStep.COMPENSATED);
            authRecord.setResponseCode("96");
            authRecord.setResponseMessage("Transaction failed - compensated: " + reason);
            authRecordRepository.save(authRecord);

            // Publish event
            eventPublisher.publishAuthorizationVoided(authRecord, reason);

        } catch (Exception e) {
            log.error("Compensation failed for authorization: {}", authorizationCode, e);
            authRecord.setStatus(AuthStatus.FAILED);
            authRecordRepository.save(authRecord);
        }
    }

    private AuthRecord createAuthRecord(String idempotencyKey, AuthorizeRequest request) {
        AuthRecord record = AuthRecord.builder()
                .idempotencyKey(idempotencyKey)
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .channel(request.getChannel())
                .merchantName(request.getMerchantName())
                .merchantCategoryCode(request.getMerchantCategoryCode())
                .terminalId(request.getTerminalId())
                .acquirerId(request.getAcquirerId())
                .retrievalReferenceNumber(request.getRetrievalReferenceNumber())
                .systemTraceAuditNumber(request.getSystemTraceAuditNumber())
                .status(AuthStatus.PROCESSING)
                .sagaStep(SagaStep.RECEIVED)
                .build();

        return authRecordRepository.save(record);
    }

    private AuthorizeResponse buildResponseFromRecord(AuthRecord record, boolean idempotentReplay) {
        boolean isApproved = "00".equals(record.getResponseCode());

        return AuthorizeResponse.builder()
                .responseCode(record.getResponseCode())
                .responseMessage(record.getResponseMessage())
                .authorizationCode(record.getAuthorizationCode())
                .idempotencyKey(record.getIdempotencyKey())
                .pan(maskPan(record.getPanLastFour()))
                .amount(record.getAmount())
                .currency(record.getCurrency())
                .holdId(record.getHoldId())
                .approvedAt(isApproved ? record.getProcessedAt() : null)
                .declinedAt(!isApproved ? record.getProcessedAt() : null)
                .idempotentReplay(idempotentReplay)
                .build();
    }

    private String generateAuthCode() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String hashPan(String pan) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(pan.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    private String maskPan(String lastFour) {
        return "************" + (lastFour != null ? lastFour : "****");
    }
}
