package com.interswitch.capstone.infrastructure.client;

import com.interswitch.capstone.application.dto.CbsAccountResponse;
import com.interswitch.capstone.application.dto.CbsHoldResponse;
import com.interswitch.capstone.application.exception.CbsUnavailableException;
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
 * WebClient wrapper for all CBS calls.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CbsClient {

    private final WebClient webClient;

    @Value("${cbs.base-url}")
    private String cbsBaseUrl;

    /**
     * Get account balance.
     */
    public CbsAccountResponse getBalance(String accountId) {
        log.info("Calling CBS to get balance for account: {}", accountId);

        try {
            return webClient.get()
                    .uri(cbsBaseUrl + "/api/v1/accounts/{accountId}/balance", accountId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            Mono.error(new RuntimeException("Account not found or not active")))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            Mono.error(new CbsUnavailableException("CBS returned 5xx error")))
                    .bodyToMono(CbsAccountResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error calling CBS getBalance: {}", e.getMessage());
            throw new CbsUnavailableException(e.getMessage());
        }
    }

    /**
     * Place a hold on an account.
     */
    public CbsHoldResponse placeHold(String accountId, String authorizationCode, BigDecimal amount,
                                     String currency, String channel, String merchantName,
                                     String merchantCategoryCode, String terminalId, int expiryMinutes) {
        log.info("Calling CBS to place hold for account: {}, authCode: {}", accountId, authorizationCode);

        Map<String, Object> request = Map.of(
                "authorizationCode", authorizationCode,
                "amount", amount,
                "currency", currency,
                "channel", channel,
                "merchantName", merchantName,
                "merchantCategoryCode", merchantCategoryCode,
                "terminalId", terminalId,
                "expiryMinutes", expiryMinutes
        );

        try {
            return webClient.post()
                    .uri(cbsBaseUrl + "/api/v1/accounts/{accountId}/holds", accountId)
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            Mono.error(new RuntimeException("Insufficient funds or duplicate auth code")))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            Mono.error(new CbsUnavailableException("CBS returned 5xx error")))
                    .bodyToMono(CbsHoldResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error calling CBS placeHold: {}", e.getMessage());
            throw new CbsUnavailableException(e.getMessage());
        }
    }

    /**
     * Void a hold.
     */
    public CbsHoldResponse voidHold(String holdId, String reason, String initiator, String notes) {
        log.info("Calling CBS to void hold: {}", holdId);

        Map<String, Object> request = Map.of(
                "reason", reason,
                "initiator", initiator,
                "notes", notes
        );

        try {
            return webClient.post()
                    .uri(cbsBaseUrl + "/api/v1/accounts/holds/{holdId}/void", holdId)
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            Mono.error(new RuntimeException("Hold not found or already settled")))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            Mono.error(new CbsUnavailableException("CBS returned 5xx error")))
                    .bodyToMono(CbsHoldResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error calling CBS voidHold: {}", e.getMessage());
            throw new CbsUnavailableException(e.getMessage());
        }
    }

    /**
     * Settle a hold.
     */
    public CbsHoldResponse settleHold(String holdId, String settlementId, BigDecimal settlementAmount, String receiverAccountId) {
        log.info("Calling CBS to settle hold: {}, settlementId: {}", holdId, settlementId);

        Map<String, Object> request = Map.of(
                "settlementId", settlementId,
                "settlementAmount", settlementAmount,
                "receiverAccountId", receiverAccountId
        );

        try {
            return webClient.post()
                    .uri(cbsBaseUrl + "/api/v1/accounts/holds/{holdId}/settle", holdId)
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            Mono.error(new RuntimeException("Hold not found or already settled")))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            Mono.error(new CbsUnavailableException("CBS returned 5xx error")))
                    .bodyToMono(CbsHoldResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error calling CBS settleHold: {}", e.getMessage());
            throw new CbsUnavailableException(e.getMessage());
        }
    }
}
