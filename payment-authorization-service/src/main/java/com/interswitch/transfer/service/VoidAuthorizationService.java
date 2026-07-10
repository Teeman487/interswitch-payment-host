package com.interswitch.transfer.service;

public interface VoidAuthorizationService {

    VoidAuthorizationResponse voidAuthorization(
            String authorizationCode,
            VoidAuthorizationRequest request);
}
