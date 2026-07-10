package com.interswitch.audit.service;

public interface SettlementService {

    SettlementBatchResponse processBatch(
            SettlementBatchRequest request);
}
