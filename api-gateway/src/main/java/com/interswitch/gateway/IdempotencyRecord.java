package com.interswitch.gateway;

@Entity
@Table(name = "idempotency_records")
public class IdempotencyRecord {

    ///

    private String requestHash;
}
