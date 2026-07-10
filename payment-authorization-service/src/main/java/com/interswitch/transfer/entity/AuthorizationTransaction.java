package com.interswitch.transfer.entity;

@Entity
@Table(name = "authorization_transactions")
public class AuthorizationTransaction {

    ...

    private Instant expiresAt;

    private Boolean compensated;

    private Instant compensationAt;
}
