package com.interswitch.audit.service;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditServiceImpl
        implements AuditService {

    @Override
    public void recordApproved(
            AuthorizationTransaction txn) {

        save(
                txn,
                AuditEventType.AUTHORIZATION_APPROVED);
    }


    @Override
    public void recordVoid(
            AuthorizationTransaction txn) {

        save(
                txn,
                AuditEventType.AUTHORIZATION_VOIDED);
    }

    @Override
    public void recordSettlement(
            AuthorizationTransaction txn) {

        save(
                txn,
                AuditEventType.SETTLEMENT_COMPLETED);
    }


    private void save(
            AuthorizationTransaction txn,
            AuditEventType type) {

        AuditEvent event =
                new AuditEvent();

        event.setAuthorizationCode(
                txn.getAuthorizationCode());

        event.setEventType(type);

        event.setAmount(
                txn.getAmount());

        event.setCurrency(
                txn.getCurrency());

        event.setChannel(
                txn.getChannel());

        event.setResponseCode(
                txn.getResponseCode());

        event.setOccurredAt(
                Instant.now());

        repository.save(event);
    }


}
