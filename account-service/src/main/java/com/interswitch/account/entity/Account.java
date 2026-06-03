package com.banking.account.entity;

import com.banking.commons.enums.AccountStatus;
import com.banking.commons.enums.KycTiers;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Data
@Setter
@Getter
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @Column(unique = true, nullable = false, length = 10)
    private String accountNumber;
    @Column(nullable = false)
    private String userId;
    @Column(nullable = false)
    private String accountName;
    @Column(nullable = false)
    private String accountType;
    @Column(nullable = false, length = 3)
    private String currency = "NGN";
    private BigDecimal ledgerBalance = BigDecimal.ZERO;
    private BigDecimal availableBalance =  BigDecimal.ZERO;
    @Enumerated(EnumType.STRING)
    private AccountStatus accountStatus =  AccountStatus.ACTIVE;
    @Enumerated(EnumType.STRING)
    private KycTiers tiers = KycTiers.TIER_1;
    @Column(updatable = false)
    private Instant createdAt =  Instant.now();
    private Instant updatedAt =   Instant.now();

    @PreUpdate
    public void onUpdate(){
        this.updatedAt = Instant.now();
    }
}
