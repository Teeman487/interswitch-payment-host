package com.interswitch.ledger.service.feignClient;

import com.banking.commons.dtos.ApiResponseWrapper;
import com.banking.ledger.dtos.BalanceUpdateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "account-service", url = "${services.account-service.url}")
public interface AccountServiceClient {
    @PutMapping("/api/v1/internal/accounts/{accountNumber}/balance")
    ApiResponseWrapper<Void> updateBalance(@PathVariable String accountNumber, @RequestBody BalanceUpdateRequest request);
}
