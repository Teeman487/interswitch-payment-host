package com.interswitch.transfer.service;

@Service
@RequiredArgsConstructor
@Transactional
public class VoidAuthorizationServiceImpl
        implements VoidAuthorizationService {

    private final AuthorizationRepository authorizationRepository;

    private final CbsClient cbsClient;

    private final CmsClient cmsClient;

    private final AuditService auditService;

    private final KafkaPublisher kafkaPublisher;

    @Override
    public VoidAuthorizationResponse voidAuthorization(
            String authorizationCode,
            VoidAuthorizationRequest request) {

        AuthorizationTransaction txn =
                authorizationRepository
                        .findByAuthorizationCode(
                                authorizationCode)
                        .orElseThrow(
                                AuthorizationNotFoundException::new);

        if (txn.getStatus() == AuthorizationStatus.VOIDED) {

            return buildResponse(txn);
        }

        if (txn.getStatus() == AuthorizationStatus.SETTLED) {

            throw new InvalidAuthorizationStateException(
                    "Settled transactions cannot be voided");
        }

        VoidHoldResponse holdResponse =
                cbsClient.voidHold(
                        txn.getHoldId(),
                        new VoidHoldRequest(
                                request.getReason(),
                                "CAPSTONE",
                                request.getNotes()));

        cmsClient.rollbackVelocity(
                txn.getCardId(),
                VelocityRollbackRequest.builder()
                        .authorizationCode(
                                authorizationCode)
                        .amount(
                                txn.getAmount())
                        .reason(
                                request.getReason())
                        .build());

        txn.setStatus(
                AuthorizationStatus.VOIDED);

        txn.setVoidedAt(
                Instant.now());

        authorizationRepository.save(txn);

        auditService.recordVoid(txn);

        kafkaPublisher.publishVoided(txn);

        return buildResponse(txn);
    }

    private VoidAuthorizationResponse buildResponse(
            AuthorizationTransaction txn) {

        return VoidAuthorizationResponse.builder()
                .authorizationCode(
                        txn.getAuthorizationCode())
                .status(
                        txn.getStatus().name())
                .holdVoided(true)
                .countersRolledBack(true)
                .voidedAt(
                        txn.getVoidedAt())
                .build();
    }
}