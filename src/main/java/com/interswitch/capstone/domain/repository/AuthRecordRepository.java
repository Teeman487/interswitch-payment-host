package com.interswitch.capstone.domain.repository;

import com.interswitch.capstone.domain.entity.AuthRecord;
import com.interswitch.capstone.domain.enums.AuthStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * AuthRecord repository as per LLD specification.
 */
@Repository
public interface AuthRecordRepository extends JpaRepository<AuthRecord, String> {

    Optional<AuthRecord> findByIdempotencyKey(String idempotencyKey);

    Optional<AuthRecord> findByAuthorizationCode(String authorizationCode);

    boolean existsByIdempotencyKey(String idempotencyKey);

    boolean existsByAuthorizationCode(String authorizationCode);

    List<AuthRecord> findByStatusAndCreatedAtBefore(AuthStatus status, Instant before);
}
