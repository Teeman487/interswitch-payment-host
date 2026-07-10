package com.interswitch.capstone.infrastructure.client;

import com.interswitch.capstone.application.dto.*;
import com.interswitch.capstone.application.exception.CmsUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Map;

/**
 * WebClient wrapper for all CMS calls.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CmsClient {

    private final WebClient webClient;

    @Value("${cms.base-url}")
    private String cmsBaseUrl;

    /**
     * Look up card by PAN hash.
     */
    public CmsCardLookupResponse lookupCard(String panHash, String expiryDate) {
        log.info("Calling CMS to lookup card by PAN hash");

        Map<String, String> request = Map.of(
                "panHash", panHash,
                "expiryDate", expiryDate
        );

        try {
            return webClient.post()
                    .uri(cmsBaseUrl + "/api/v1/cards/lookup")
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            Mono.error(new RuntimeException("Card not found or expired")))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            Mono.error(new CmsUnavailableException("CMS returned 5xx error")))
                    .bodyToMono(CmsCardLookupResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error calling CMS lookupCard: {}", e.getMessage());
            throw new CmsUnavailableException(e.getMessage());
        }
    }

    /**
     * Verify PIN.
     */
    public CmsPinVerifyResponse verifyPin(String cardId, String plainPin) {
        log.info("Calling CMS to verify PIN for card: {}", cardId);

        Map<String, String> request = Map.of("plainPin", plainPin);

        try {
            return webClient.post()
                    .uri(cmsBaseUrl + "/api/v1/cards/{cardId}/pin/verify", cardId)
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            Mono.error(new RuntimeException("Card not found")))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            Mono.error(new CmsUnavailableException("CMS returned 5xx error")))
                    .bodyToMono(CmsPinVerifyResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error calling CMS verifyPin: {}", e.getMessage());
            throw new CmsUnavailableException(e.getMessage());
        }
    }

    /**
     * Get card status.
     */
    public CmsCardLookupResponse getCardStatus(String cardId) {
        log.info("Calling CMS to get card status: {}", cardId);

        try {
            return webClient.get()
                    .uri(cmsBaseUrl + "/api/v1/cards/{cardId}/status", cardId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            Mono.error(new RuntimeException("Card not found")))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            Mono.error(new CmsUnavailableException("CMS returned 5xx error")))
                    .bodyToMono(CmsCardLookupResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error calling CMS getCardStatus: {}", e.getMessage());
            throw new CmsUnavailableException(e.getMessage());
        }
    }

    /**
     * Get limit profile.
     */
    public CmsLimitProfileResponse getLimitProfile(String cardId) {
        log.info("Calling CMS to get limit profile for card: {}", cardId);

        try {
            return webClient.get()
                    .uri(cmsBaseUrl + "/api/v1/cards/{cardId}/limits", cardId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            Mono.error(new RuntimeException("Card or limit profile not found")))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            Mono.error(new CmsUnavailableException("CMS returned 5xx error")))
                    .bodyToMono(CmsLimitProfileResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error calling CMS getLimitProfile: {}", e.getMessage());
            throw new CmsUnavailableException(e.getMessage());
        }
    }

    /**
     * Record velocity event.
     */
    public CmsVelocityResponse recordVelocityEvent(String cardId, String authorizationCode,
                                                   String retrievalReferenceNumber, String systemTraceAuditNumber,
                                                   BigDecimal amount, String currency, String channel,
                                                   String merchantName, String merchantCategoryCode,
                                                   String terminalId, String status, String responseCode,
                                                   boolean idempotentReplay) {
        log.info("Calling CMS to record velocity event for card: {}", cardId);

        Map<String, Object> request = Map.of(
                "authorizationCode", authorizationCode,
                "retrievalReferenceNumber", retrievalReferenceNumber,
                "systemTraceAuditNumber", systemTraceAuditNumber,
                "amount", amount,
                "currency", currency,
                "channel", channel,
                "merchantName", merchantName,
                "merchantCategoryCode", merchantCategoryCode,
                "terminalId", terminalId,
                "status", status,
                "responseCode", responseCode,
                "idempotentReplay", idempotentReplay
        );

        try {
            return webClient.post()
                    .uri(cmsBaseUrl + "/api/v1/cards/{cardId}/velocity", cardId)
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            Mono.error(new RuntimeException("Duplicate velocity event or card not found")))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            Mono.error(new CmsUnavailableException("CMS returned 5xx error")))
                    .bodyToMono(CmsVelocityResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error calling CMS recordVelocityEvent: {}", e.getMessage());
            throw new CmsUnavailableException(e.getMessage());
        }
    }

    /**
     * Rollback velocity counters.
     */
    public CmsVelocityResponse rollbackVelocityCounters(String cardId, String authorizationCode,
                                                        BigDecimal amount, String reason) {
        log.info("Calling CMS to rollback velocity counters for card: {}", cardId);

        Map<String, Object> request = Map.of(
                "authorizationCode", authorizationCode,
                "amount", amount,
                "reason", reason
        );

        try {
            return webClient.post()
                    .uri(cmsBaseUrl + "/api/v1/cards/{cardId}/velocity/rollback", cardId)
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            Mono.error(new RuntimeException("Card or transaction not found")))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            Mono.error(new CmsUnavailableException("CMS returned 5xx error")))
                    .bodyToMono(CmsVelocityResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error calling CMS rollbackVelocityCounters: {}", e.getMessage());
            throw new CmsUnavailableException(e.getMessage());
        }
    }
}
