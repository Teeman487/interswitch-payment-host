package com.interswitch.audit.service;

public interface AuditService {

    void recordApproved(
            AuthorizationTransaction txn);

    void recordVoid(
            AuthorizationTransaction txn);

    void recordSettlement(
            AuthorizationTransaction txn);

    AuditTrailResponse search(
            AuditSearchRequest request);
}
