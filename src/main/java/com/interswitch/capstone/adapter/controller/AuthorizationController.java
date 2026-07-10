package com.interswitch.capstone.adapter.controller;

import com.interswitch.capstone.application.dto.request.AuthorizeRequest;
import com.interswitch.capstone.application.dto.request.VoidAuthorizationRequest;
import com.interswitch.capstone.application.dto.response.AuthorizationStatusResponse;
import com.interswitch.capstone.application.dto.response.AuthorizeResponse;
import com.interswitch.capstone.application.dto.response.VoidAuthorizationResponse;
import com.interswitch.capstone.application.exception.AuthorizationNotFoundException;
import com.interswitch.capstone.application.saga.AuthorizationSaga;
import com.interswitch.capstone.domain.repository.AuthRecordRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

/**
 * AuthorizationController as per LLD specification.
 * Endpoints: CAP-01, CAP-02, CAP-03
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AuthorizationController {

    private final AuthorizationSaga authorizationSaga;
    private final AuthRecordRepository authRecordRepository;

    /**
     * CAP-01: Authorize a card transaction (primary endpoint).
     * POST /api/v1/switch/authorize
     */
    @PostMapping("/switch/authorize")
    @ResponseStatus(HttpStatus.OK)
    public AuthorizeResponse authorize(
            @Valid @RequestBody AuthorizeRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        // Generate idempotency key if not provided
        if (idempotencyKey == null || idempotencyKey.isEmpty()) {
            idempotencyKey = UUID.randomUUID().toString();
        }

        log.info("POST /api/v1/switch/authorize - Authorization request, idempotencyKey: {}", idempotencyKey);
        return authorizationSaga.execute(idempotencyKey, request);
    }

    /**
     * CAP-02: Get authorization status.
     * GET /api/v1/auth/{authorizationCode}/status
     */
    @GetMapping("/auth/{authorizationCode}/status")
    public AuthorizationStatusResponse getStatus(
            @PathVariable String authorizationCode,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        log.info("GET /api/v1/auth/{}/status - Getting authorization status", authorizationCode);

        var record = authRecordRepository.findByAuthorizationCode(authorizationCode)
                .orElseThrow(() -> new AuthorizationNotFoundException(authorizationCode));

        return AuthorizationStatusResponse.builder()
                .authorizationCode(record.getAuthorizationCode())
                .status(record.getStatus().name())
                .responseCode(record.getResponseCode())
                .holdId(record.getHoldId())
                .amount(record.getAmount())
                .currency(record.getCurrency())
                .channel(record.getChannel())
                .merchantName(record.getMerchantName())
                .approvedAt("00".equals(record.getResponseCode()) ? record.getProcessedAt() : null)
                .expiresAt(null)  // Could be fetched from CBS if needed
                .idempotencyKey(record.getIdempotencyKey())
                .build();
    }

    /**
     * CAP-03: Void an authorization (manual / Saga compensation).
     * POST /api/v1/auth/{authorizationCode}/void
     */
    @PostMapping("/auth/{authorizationCode}/void")
    public VoidAuthorizationResponse voidAuthorization(
            @PathVariable String authorizationCode,
            @Valid @RequestBody VoidAuthorizationRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        log.info("POST /api/v1/auth/{}/void - Voiding authorization, reason: {}", authorizationCode, request.getReason());

        authorizationSaga.compensate(authorizationCode, request.getReason() + ": " + request.getNotes());

        return VoidAuthorizationResponse.builder()
                .authorizationCode(authorizationCode)
                .status("VOIDED")
                .holdVoided(true)
                .countersRolledBack(true)
                .voidedAt(Instant.now())
                .build();
    }
}
