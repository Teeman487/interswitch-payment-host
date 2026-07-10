package com.interswitch.capstone.domain.repository;

import com.interswitch.capstone.domain.entity.AuditEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;

/**
 * AuditEvent repository as per LLD specification.
 */
@Repository
public interface AuditEventRepository extends JpaRepository<AuditEvent, String> {

    Page<AuditEvent> findByAuthorizationCode(String authorizationCode, Pageable pageable);

    Page<AuditEvent> findByTopic(String topic, Pageable pageable);

    Page<AuditEvent> findByOccurredAtBetween(Instant fromDate, Instant toDate, Pageable pageable);

    boolean existsByEventId(String eventId);
}
