package com.interswitch.audit.service;

@Service
@RequiredArgsConstructor
public class KafkaPublisherImpl
        implements KafkaPublisher {

    private final KafkaTemplate<String, Object> kafka;

//    authorization.approved
//
//    authorization.voided
//
//    settlement.completed


    @Override
    public void publishVoided(
            AuthorizationTransaction txn) {

        kafka.send(
                "authorization.voided",
                txn.getAuthorizationCode(),
                txn);
    }
