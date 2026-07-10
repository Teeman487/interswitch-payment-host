package com.interswitch.audit.service;

public interface KafkaPublisher {

    void publishApproved(
            AuthorizationTransaction txn,
            String panLastFour);

    void publishVoided(
            AuthorizationTransaction txn);

    void publishSettlement(
            AuthorizationTransaction txn);
}