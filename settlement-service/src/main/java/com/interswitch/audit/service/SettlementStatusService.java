package com.interswitch.audit.service;

public interface SettlementStatusService {

    SettlementBatchStatusResponse status(
            String batchId);
}
