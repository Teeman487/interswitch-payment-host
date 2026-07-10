package com.interswitch.transfer.service;

public class AuthorizationSagaServiceImpl {
    private final CmsClient cmsClient;

    private final CbsClient cbsClient;

    private final AuthorizationRepository authorizationRepository;

    private final IdempotencyRepository idempotencyRepository;

    private final KafkaPublisher kafkaPublisher;

    private final PinBlockDecryptor pinBlockDecryptor;

    private final PanHasher panHasher;


    @Override
    public AuthorizeTransactionResponse authorize(
            String idempotencyKey,
            AuthorizeTransactionRequest request) {

        Optional<IdempotencyRecord> existing =
                idempotencyRepository
                        .findByIdempotencyKey(
                                idempotencyKey);

        if(existing.isPresent()) {

            return deserialize(
                    existing.get()
                            .getResponseBody());
        }

        String authorizationCode =
                AuthorizationCodeGenerator.generate();

        CmsCardLookupResponse card =
                cmsClient.lookup(
                        new CmsCardLookupRequest(
                                panHash,
                                request.getExpiryDate()
                        )
                );

        String plainPin =
                pinBlockDecryptor.decrypt(
                        request.getPinBlock());

        CmsPinVerifyResponse pinResult =
                cmsClient.verifyPin(
                        card.getCardId(),
                        new CmsPinVerifyRequest(
                                plainPin));

}
