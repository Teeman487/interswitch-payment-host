package com.interswitch.capstone.adapter.controller;

import com.interswitch.capstone.application.dto.response.AuditTrailResponse;
import com.interswitch.capstone.domain.entity.AuditEvent;
import com.interswitch.capstone.domain.repository.AuditEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AuditController as per LLD specification.
 * Endpoint: CAP-06
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditEventRepository auditEventRepository;

    /**
     * CAP-06: Get audit trail for an authorization.
     * GET /api/v1/audit/trail
     */
    @GetMapping("/trail")
    public AuditTrailResponse getAuditTrail(
            @RequestParam(required = false) String authorizationCode,
            @RequestParam(required = false) String cardId,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        log.info("GET /api/v1/audit/trail - Getting audit trail");

        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "occurredAt"));
        Page<AuditEvent> events;

        if (authorizationCode != null) {
            events = auditEventRepository.findByAuthorizationCode(authorizationCode, pageable);
        } else if (fromDate != null && toDate != null) {
            Instant from = LocalDate.parse(fromDate).atStartOfDay(ZoneOffset.UTC).toInstant();
            Instant to = LocalDate.parse(toDate).plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
            events = auditEventRepository.findByOccurredAtBetween(from, to, pageable);
        } else {
            events = auditEventRepository.findAll(pageable);
        }

        List<AuditTrailResponse.AuditEventItem> items = events.getContent().stream()
                .map(this::mapToItem)
                .collect(Collectors.toList());

        return AuditTrailResponse.builder()
                .events(items)
                .page(events.getNumber())
                .totalElements(events.getTotalElements())
                .build();
    }

    private AuditTrailResponse.AuditEventItem mapToItem(AuditEvent event) {
        return AuditTrailResponse.AuditEventItem.builder()
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .authorizationCode(event.getAuthorizationCode())
                .amount(event.getAmount())
                .currency(event.getCurrency())
                .channel(null)  // Extract from payload if needed
                .responseCode(event.getResponseCode())
                .occurredAt(event.getOccurredAt())
                .build();
    }
}
