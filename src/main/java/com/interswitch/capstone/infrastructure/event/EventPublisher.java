package com.interswitch.capstone.infrastructure.event;

import com.interswitch.capstone.domain.entity.AuthRecord;
import com.interswitch.capstone.domain.entity.SettlementRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Kafka event publisher.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventPublisher {

    private final KafkaTemplate<String, Map<String, Object>> kafkaTemplate;

    public void publishAuthorizationApproved(AuthRecord authRecord) {
        log.info("Publishing authorization.approved event: {}", authRecord.getAuthorizationCode());

        Map<String, Object> event = Map.of(
                "eventId", UUID.randomUUID().toString(),
                "topic", "authorization.approved",
                "authorizationCode", authRecord.getAuthorizationCode(),
                "panLastFour", authRecord.getPanLastFour(),
                "amount", authRecord.getAmount(),
                "currency", authRecord.getCurrency(),
                "merchantName", authRecord.getMerchantName(),
                "channel", authRecord.getChannel(),
                "holdId", authRecord.getHoldId(),
                "occurredAt", Instant.now().toString()
        );

        kafkaTemplate.send("authorization.approved", authRecord.getAuthorizationCode(), event);
    }

    public void publishAuthorizationDeclined(AuthRecord authRecord) {
        log.info("Publishing authorization.declined event");

        Map<String, Object> event = Map.of(
                "eventId", UUID.randomUUID().toString(),
                "topic", "authorization.declined",
                "authorizationCode", authRecord.getAuthorizationCode(),
                "panLastFour", authRecord.getPanLastFour(),
                "amount", authRecord.getAmount(),
                "currency", authRecord.getCurrency(),
                "responseCode", authRecord.getResponseCode(),
                "responseMessage", authRecord.getResponseMessage(),
                "occurredAt", Instant.now().toString()
        );

        kafkaTemplate.send("authorization.declined", event);
    }

    public void publishAuthorizationVoided(AuthRecord authRecord, String reason) {
        log.info("Publishing authorization.voided event: {}", authRecord.getAuthorizationCode());

        Map<String, Object> event = Map.of(
                "eventId", UUID.randomUUID().toString(),
                "topic", "authorization.voided",
                "authorizationCode", authRecord.getAuthorizationCode(),
                "panLastFour", authRecord.getPanLastFour(),
                "amount", authRecord.getAmount(),
                "reason", reason,
                "occurredAt", Instant.now().toString()
        );

        kafkaTemplate.send("authorization.voided", authRecord.getAuthorizationCode(), event);
    }

    public void publishSettlementCompleted(SettlementRecord record) {
        log.info("Publishing settlement.completed event: {}", record.getSettlementId());

        Map<String, Object> event = Map.of(
                "eventId", UUID.randomUUID().toString(),
                "topic", "settlement.completed",
                "settlementId", record.getSettlementId(),
                "authorizationCode", record.getAuthorizationCode(),
                "settledAmount", record.getSettlementAmount(),
                "currency", record.getCurrency(),
                "occurredAt", Instant.now().toString()
        );

        kafkaTemplate.send("settlement.completed", record.getSettlementId(), event);
    }

    public void publishSettlementFailed(SettlementRecord record, String reason) {
        log.info("Publishing settlement.failed event: {}", record.getSettlementId());

        Map<String, Object> event = Map.of(
                "eventId", UUID.randomUUID().toString(),
                "topic", "settlement.failed",
                "settlementId", record.getSettlementId(),
                "authorizationCode", record.getAuthorizationCode(),
                "reason", reason,
                "occurredAt", Instant.now().toString()
        );

        kafkaTemplate.send("settlement.failed", record.getSettlementId(), event);
    }
}
